package com.yoedu.backend.parent;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ParentRepository
        extends JpaRepository<Parent, Long> {

    boolean existsByPhone(String phone);
}