package com.yoedu.backend.common.error;

public class InvalidBusinessRuleException
        extends RuntimeException {

    public InvalidBusinessRuleException(String message) {
        super(message);
    }
}