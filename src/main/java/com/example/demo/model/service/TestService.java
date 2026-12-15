package com.example.demo.model.service;

import java.util.List;

import com.example.demo.model.domain.TestDB;
import com.example.demo.model.repository.TestRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TestService {

    private final TestRepository testRepository;

    public TestService(TestRepository testRepository) {
        this.testRepository = testRepository;
    }

    public TestDB findByName(String name) {
        return testRepository.findByName(name);
    }

    public List<TestDB> findAll() {
        return testRepository.findAll();
    }

    @Transactional
    public void saveSampleDataIfEmpty() {
        if (testRepository.count() > 0) {
            return;
        }

        testRepository.save(new TestDB("홍길동", "hong@example.com", "서울시", 25, "남"));
        testRepository.save(new TestDB("아저씨", "ajussi@example.com", "인천시", 40, "남"));
        testRepository.save(new TestDB("김영희", "younghee@example.com", "안양시", 30, "여"));
        testRepository.save(new TestDB("이철수", "chulsoo@example.com", "수원시", 22, "남"));
    }
}
