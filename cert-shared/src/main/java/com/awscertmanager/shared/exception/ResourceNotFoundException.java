package com.awscertmanager.shared.exception;

import java.util.UUID;

public class ResourceNotFoundException extends BusinessException {

    public ResourceNotFoundException(String resource, UUID id) {
        super(resource + " not found with id: " + id,
              org.springframework.http.HttpStatus.NOT_FOUND);
    }

    public ResourceNotFoundException(String resource, String field, String value) {
        super(resource + " not found with " + field + ": " + value,
              org.springframework.http.HttpStatus.NOT_FOUND);
    }
}
