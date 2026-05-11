package com.ibm.geoalert.exception;

public class JiraIntegrationException extends RuntimeException {
    public JiraIntegrationException(String message) {
        super(message);
    }
    
    public JiraIntegrationException(String message, Throwable cause) {
        super(message, cause);
    }
}

// Made with Bob
