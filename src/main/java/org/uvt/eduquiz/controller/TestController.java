package org.uvt.eduquiz.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.uvt.eduquiz.entity.Test;
import org.uvt.eduquiz.service.impl.TestServiceImpl;

import java.util.List;

@RestController
@RequestMapping("/api/tests")
public class TestController {

    private final TestServiceImpl testService;

    public TestController(TestServiceImpl testService) {
        this.testService = testService;
    }

    @GetMapping
    public ResponseEntity<List<Test>> getAll() {
        return ResponseEntity.ok(testService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Test> getById(@PathVariable Long id) {
        return ResponseEntity.ok(testService.findById(id));
    }

    @PostMapping
    public ResponseEntity<Test> create(@RequestBody Test test) {
        return ResponseEntity.status(HttpStatus.CREATED).body(testService.create(test));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Test> update(@PathVariable Long id, @RequestBody Test test) {
        return ResponseEntity.ok(testService.update(id, test));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        testService.delete(id);
        return ResponseEntity.noContent().build();
    }
}