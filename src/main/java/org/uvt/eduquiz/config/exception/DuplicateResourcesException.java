package org.uvt.eduquiz.config.exception;

public class DuplicateResourcesException extends RuntimeException {
    public DuplicateResourcesException(String message) {
        super(message);
    }
}