package com.yoedu.backend.teacher;

public class DuplicateTeacherException extends RuntimeException {

    public DuplicateTeacherException(String message) {
        super(message);
    }
}