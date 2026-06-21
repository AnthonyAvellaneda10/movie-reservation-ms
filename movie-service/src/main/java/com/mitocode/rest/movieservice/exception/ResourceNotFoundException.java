package com.mitocode.rest.movieservice.exception;

import java.util.UUID;

public class ResourceNotFoundException extends RuntimeException {

    private final String resourceName;
    private final UUID resourceId;

    public ResourceNotFoundException(String resourceName, UUID resourceId) {
        super(resourceName + " with ID " + resourceId + " was not found");
        this.resourceName = resourceName;
        this.resourceId = resourceId;
    }

    public String getResourceName() {
        return resourceName;
    }

    public UUID getResourceId() {
        return resourceId;
    }
}
