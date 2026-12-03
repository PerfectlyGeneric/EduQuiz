package org.uvt.eduquiz.dto;

public record SeedResponse(
        boolean seeded,
        String message,
        int coursesCreated,
        int quizzesCreated,
        int questionsCreated
) {
}
