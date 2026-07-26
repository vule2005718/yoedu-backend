package com.yoedu.backend.student;

public class DuplicateStudentCodeException extends RuntimeException {

    public DuplicateStudentCodeException(String message) {
        super(message);
    }
}