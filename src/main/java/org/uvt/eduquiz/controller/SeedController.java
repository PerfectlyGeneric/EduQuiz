package org.uvt.eduquiz.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.uvt.eduquiz.dto.SeedResponse;
import org.uvt.eduquiz.service.SeedService;

@RestController
@RequestMapping("/api/seed")
public class SeedController {

    private final SeedService seedService;

    public SeedController(SeedService seedService) {
        this.seedService = seedService;
    }

    @PostMapping({"", "/"})
    public ResponseEntity<SeedResponse> seedSampleData() {
        return ResponseEntity.ok(seedService.seedSampleData());
    }
}
