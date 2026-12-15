package com.example.demo;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import com.example.demo.model.domain.*;
import com.example.demo.model.repository.*;
import com.example.demo.model.service.EnrollmentService;
import com.example.demo.model.service.TestService;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

// [13주차] 동시성 제어 : 같은 순간에 여러 스레드가 신청해도 정원 · 중복 · 교착이 지켜지는지 확인한다
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ConcurrencyTests {
    @Autowired EnrollmentService service;
    @Autowired PostRepository posts;
    @Autowired MemberRepository members;
    @Autowired EnrollmentRepository enrollments;
    @Autowired CommentRepository comments;
    @Autowired PasswordEncoder encoder;
    @Autowired MockMvc mvc;
    @Autowired TestService testService;
    @Autowired TestRepository testRepository;

    Member writer;

    @BeforeEach void setup() {
        writer = member("cc-writer");
    }

    @AfterEach void cleanup() {
        SecurityContextHolder.clearContext();
        enrollments.deleteAll(); comments.deleteAll(); posts.deleteAll(); members.deleteAll();
        testRepository.deleteAll();
    }

    @Test void thirtyUsersAtOnceNeverExceedCapacity() throws Exception {
        Post e = recruit("E 정원 5", 5);
        List<String> users = new ArrayList<>();
        for (int i = 1; i <= 30; i++) users.add(member(String.format("cc-user%02d", i)).getUsername());

        Map<String, Integer> result = rush(users, i -> List.of(e.getId()));

        assertThat(result.get("success")).isEqualTo(5);
        assertThat(result.get("rejected")).isEqualTo(25);
        assertThat(result.get("error")).isZero(); // 500 (교착 · 예상 못 한 예외) 없음
        assertThat(posts.findById(e.getId()).orElseThrow().getAppliedCount()).isEqualTo(5);
        assertThat(enrollments.count()).isEqualTo(5);
    }

    @Test void sameUserFiveTimesAtOnceEnrollsOnlyOnce() throws Exception {
        Post e = recruit("E 정원 5", 5);
        String user01 = member("cc-user01").getUsername();

        Map<String, Integer> result = rush(Collections.nCopies(5, user01), i -> List.of(e.getId()));

        assertThat(result.get("success")).isEqualTo(1);
        assertThat(result.get("rejected")).isEqualTo(4);
        assertThat(result.get("error")).isZero();
        assertThat(enrollments.count()).isEqualTo(1);
        assertThat(posts.findById(e.getId()).orElseThrow().getAppliedCount()).isEqualTo(1);
    }

    @Test void reversedOrderDoesNotDeadlock() throws Exception { // 연습 ① : 짝수 번째는 G,F 순서로 보낸다
        Post f = recruit("F 정원 30", 30), g = recruit("G 정원 30", 30);
        List<String> users = new ArrayList<>();
        for (int i = 1; i <= 30; i++) users.add(member(String.format("cc-user%02d", i)).getUsername());

        Map<String, Integer> result = rush(users,
            i -> i % 2 == 0 ? List.of(g.getId(), f.getId()) : List.of(f.getId(), g.getId()));

        assertThat(result.get("success")).isEqualTo(30);
        assertThat(result.get("error")).isZero();
        assertThat(posts.findById(f.getId()).orElseThrow().getAppliedCount()).isEqualTo(30);
        assertThat(posts.findById(g.getId()).orElseThrow().getAppliedCount()).isEqualTo(30);
        assertThat(enrollments.count()).isEqualTo(60);
    }

    @Test void enrollmentApiReturns200Then409And401() throws Exception {
        Post d = recruit("D 정원 1", 1);
        Post normal = recruit("일반 글", null);
        member("cc-api1"); member("cc-api2");

        mvc.perform(post("/api/enrollments").param("postIds", String.valueOf(d.getId())).header("Authorization", basic("cc-api1")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.username").value("cc-api1"))
            .andExpect(jsonPath("$.message").value("1개 모집글 신청이 확정되었습니다."));
        mvc.perform(post("/api/enrollments").param("postIds", String.valueOf(d.getId())).header("Authorization", basic("cc-api1")))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.error").value(org.hamcrest.Matchers.startsWith("이미 신청한 모집글입니다")));
        mvc.perform(post("/api/enrollments").param("postIds", String.valueOf(d.getId())).header("Authorization", basic("cc-api2")))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.error").value(org.hamcrest.Matchers.startsWith("정원이 마감되었습니다")));
        mvc.perform(post("/api/enrollments").param("postIds", String.valueOf(normal.getId())).header("Authorization", basic("cc-api2")))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.error").value(org.hamcrest.Matchers.startsWith("모집글이 아닙니다")));
        mvc.perform(post("/api/enrollments").param("postIds", String.valueOf(d.getId())))
            .andExpect(status().isUnauthorized());
    }

    @Test void week4SampleUsersHaveAgeAndGender() { // 4주차 연습문제 : 나이 · 성별
        testRepository.deleteAll();
        testService.saveSampleDataIfEmpty();
        assertThat(testService.findAll()).hasSize(4)
            .extracting(TestDB::getName, TestDB::getAge, TestDB::getGender)
            .contains(tuple("홍길동", 25, "남"), tuple("김영희", 30, "여"));
    }

    // 모든 스레드를 출발선에 세워 두었다가 한꺼번에 출발시킨다 (rush.html 의 Promise.all 과 같은 역할)
    private Map<String, Integer> rush(List<String> users, java.util.function.IntFunction<List<Long>> postIds) throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(users.size());
        CountDownLatch ready = new CountDownLatch(users.size()), start = new CountDownLatch(1);
        AtomicInteger success = new AtomicInteger(), rejected = new AtomicInteger(), error = new AtomicInteger();
        List<Throwable> errors = new CopyOnWriteArrayList<>();
        List<Future<?>> futures = new ArrayList<>();
        for (int i = 0; i < users.size(); i++) {
            String username = users.get(i);
            List<Long> ids = postIds.apply(i + 1);
            futures.add(pool.submit(() -> {
                SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
                    username, "unused", AuthorityUtils.createAuthorityList("ROLE_USER")));
                ready.countDown();
                try {
                    start.await();
                    service.confirm(username, ids);
                    success.incrementAndGet();
                } catch (IllegalStateException e) {
                    rejected.incrementAndGet(); // API 에서는 409
                } catch (Throwable t) {
                    error.incrementAndGet(); errors.add(t); // API 에서는 500
                } finally {
                    SecurityContextHolder.clearContext();
                }
            }));
        }
        ready.await();
        start.countDown();
        for (Future<?> future : futures) future.get(60, TimeUnit.SECONDS);
        pool.shutdown();
        errors.forEach(Throwable::printStackTrace);
        return Map.of("success", success.get(), "rejected", rejected.get(), "error", error.get());
    }

    private Member member(String username) {
        Member m = new Member(); m.setUsername(username); m.setPassword(encoder.encode("1234"));
        m.setName(username); m.setRole("USER"); return members.save(m);
    }

    private Post recruit(String title, Integer capacity) {
        Post p = new Post(); p.setTitle(title); p.setContent("동시성 테스트"); p.setAuthor(writer);
        p.setCapacity(capacity); p.setCreatedAt(LocalDateTime.now()); return posts.save(p);
    }

    private String basic(String username) {
        return "Basic " + Base64.getEncoder().encodeToString((username + ":1234").getBytes(StandardCharsets.UTF_8));
    }
}
