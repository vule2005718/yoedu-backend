package com.yoedu.backend.schedule;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ScheduleSlotRepository
        extends JpaRepository<ScheduleSlot, Long> {

    boolean existsBySlotCode(String slotCode);
}