package ru.mintroxiss.media_portal.common.exception;

public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(Long id) {
        super("Article not found: " + id);
    }
}
