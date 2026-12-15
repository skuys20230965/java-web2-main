package com.example.demo.model.service;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.TreeSet;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.PersistenceContext;
import com.example.demo.model.domain.*;
import com.example.demo.model.repository.*;
import com.example.demo.model.dto.SeatMessage;
import com.example.demo.model.dto.Notification;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional(readOnly = true)
public class EnrollmentService {
    private final EnrollmentRepository enrollmentRepository;
    private final PostRepository postRepository;
    private final MemberRepository memberRepository;
    private final ApplicationEventPublisher eventPublisher;

    @PersistenceContext
    private EntityManager entityManager;

    public EnrollmentService(EnrollmentRepository enrollmentRepository, PostRepository postRepository,
                             MemberRepository memberRepository, ApplicationEventPublisher eventPublisher) {
        this.enrollmentRepository = enrollmentRepository;
        this.postRepository = postRepository;
        this.memberRepository = memberRepository;
        this.eventPublisher = eventPublisher;
    }

    @PreAuthorize("isAuthenticated()")
    public List<Enrollment> findMine(String username) {
        return enrollmentRepository.findByMember_UsernameOrderByIdDesc(username);
    }

    @Transactional
    @PreAuthorize("isAuthenticated()")
    public int confirm(String username, Collection<Long> postIds) {
        // [13주차] 연습 ① : 모두 같은 순서(번호 오름차순)로 잠가야 서로의 잠금을 기다리는 교착 상태가 생기지 않는다
        var ids = new TreeSet<Long>();
        postIds.stream().filter(Objects::nonNull).forEach(ids::add);
        if (ids.isEmpty()) throw new IllegalStateException("바구니가 비어 있습니다.");
        Member member = memberRepository.findByUsername(username)
            .orElseThrow(() -> new IllegalStateException("회원이 존재하지 않습니다."));
        for (Long id : ids) {
            Post post = postRepository.findByIdForUpdate(id) // [13주차] 단계 3 : 잠그고 읽는다 (다른 신청은 줄 서서 기다린다)
                .orElseThrow(() -> new IllegalStateException("삭제된 모집글이 바구니에 있습니다."));
            if (!post.isRecruit()) throw new IllegalStateException("모집글이 아닙니다 : " + post.getTitle());
            if (enrollmentRepository.existsByMemberAndPost(member, post)) {
                throw new IllegalStateException("이미 신청한 모집글입니다 : " + post.getTitle());
            }
            if (post.isFull()) throw new IllegalStateException("정원이 마감되었습니다 : " + post.getTitle());
            Enrollment enrollment = new Enrollment();
            enrollment.setMember(member);
            enrollment.setPost(post);
            enrollment.setCreatedAt(LocalDateTime.now());
            try {
                enrollmentRepository.save(enrollment); // INSERT 신청 내역
            } catch (DataIntegrityViolationException e) { // [13주차] 단계 4 : UNIQUE 위반 = 같은 신청이 동시에 들어왔다
                throw new IllegalStateException("이미 신청한 모집글입니다 : " + post.getTitle());
            }
            post.setAppliedCount(post.getAppliedCount() + 1);
            postRepository.save(post);
            eventPublisher.publishEvent(SeatMessage.from(post));
            String writer = post.getAuthor().getUsername();
            if (!writer.equals(username)) {
                eventPublisher.publishEvent(new Notification(writer,
                    member.getName() + "님이 '" + post.getTitle() + "' 에 신청했습니다. ("
                    + post.getAppliedCount() + "/" + post.getCapacity() + ")", post.getId()));
            }
        }
        return ids.size();
    }

    @Transactional
    @PreAuthorize("isAuthenticated()")
    public void cancel(Long id) {
        Enrollment enrollment = enrollmentRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "신청 내역이 존재하지 않습니다."));
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        if (!enrollment.getMember().getUsername().equals(username)) {
            throw new AccessDeniedException("본인의 신청만 취소할 수 있습니다.");
        }
        Post post = enrollment.getPost();
        // [13주차] 취소도 같은 모집글 행을 잠그고 최신 인원을 다시 읽는다 (동시 신청과 겹쳐도 인원이 어긋나지 않게)
        entityManager.refresh(post, LockModeType.PESSIMISTIC_WRITE);
        if (post.getAppliedCount() <= 0) throw new IllegalStateException("신청 인원을 확인할 수 없습니다.");
        enrollmentRepository.delete(enrollment);
        post.setAppliedCount(post.getAppliedCount() - 1);
        eventPublisher.publishEvent(SeatMessage.from(post));
        String writer = post.getAuthor().getUsername();
        if (!writer.equals(username)) {
            eventPublisher.publishEvent(new Notification(writer,
                enrollment.getMember().getName() + "님이 '" + post.getTitle()
                + "' 신청을 취소했습니다.", post.getId()));
        }
    }
}
