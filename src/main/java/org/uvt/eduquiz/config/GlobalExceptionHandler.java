package org.uvt.eduquiz.config;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.uvt.eduquiz.config.exception.DuplicateResourcesException;
import org.uvt.eduquiz.config.exception.QuizUnavailableException;
import org.uvt.eduquiz.config.exception.ResourceNotFoundException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ProblemDetail handleResourceNotFoundException(ResourceNotFoundException ex) {
        return buildProblemDetail(HttpStatus.NOT_FOUND, "Resource Not Found", ex.getMessage());
    }

    @ExceptionHandler(DuplicateResourcesException.class)
    public ProblemDetail handleDuplicateResourcesException(DuplicateResourcesException ex) {
        return buildProblemDetail(HttpStatus.CONFLICT, "Duplicate resource found", ex.getMessage());
    }

    @ExceptionHandler(QuizUnavailableException.class)
    public ProblemDetail handleQuizUnavailableException(QuizUnavailableException ex) {
        return buildProblemDetail(HttpStatus.FORBIDDEN, "Quiz Unavailable", ex.getMessage());
    }

    private ProblemDetail buildProblemDetail(HttpStatus status, String title, String message) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(status, message);
        problemDetail.setTitle(title);
        // Angular components read `err?.error?.message` in addition to RFC 7807 `detail`.
        problemDetail.setProperty("message", message);
        return problemDetail;
    }
}
