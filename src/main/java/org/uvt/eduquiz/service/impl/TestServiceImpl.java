package org.uvt.eduquiz.service.impl;

import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.uvt.eduquiz.entity.Test;
import org.uvt.eduquiz.repository.TestRepository;

import java.util.List;

@Service
@Transactional
public class TestServiceImpl {

    private final TestRepository testRepository;

    public TestServiceImpl(TestRepository testRepository) {
        this.testRepository = testRepository;
    }

    public List<Test> findAll() {
        return testRepository.findAll();
    }

    public Test findById(Long id) {
        return testRepository.findById(id).orElse(null);
    }

    public Test create(Test test) {
        test.setId(null);
        return testRepository.save(test);
    }

    public Test update(Long id, Test test) {
        Test existing = findById(id);
        existing.setValue(test.getValue());
        return testRepository.save(existing);
    }

    public void delete(Long id) {
        Test existing = findById(id);
        testRepository.delete(existing);
    }
}
