package com.yoedu.backend.schedule;

import com.yoedu.backend.common.error.InvalidBusinessRuleException;
import com.yoedu.backend.common.error.ResourceConflictException;
import com.yoedu.backend.common.error.ResourceNotFoundException;
import com.yoedu.backend.schedule.dto.CreateScheduleSlotRequest;
import com.yoedu.backend.schedule.dto.ScheduleSlotResponse;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class ScheduleSlotService {

    private final ScheduleSlotRepository scheduleSlotRepository;
    private final EntityManager entityManager;

    public ScheduleSlotService(
            ScheduleSlotRepository scheduleSlotRepository,
            EntityManager entityManager
    ) {
        this.scheduleSlotRepository = scheduleSlotRepository;
        this.entityManager = entityManager;
    }

    @Transactional
    public ScheduleSlotResponse create(
            CreateScheduleSlotRequest request
    ) {
        if (scheduleSlotRepository.existsBySlotCode(
                request.slotCode()
        )) {
            throw new ResourceConflictException(
                    "Schedule slot code already exists: "
                            + request.slotCode()
            );
        }

        validateTimeRange(
                request.startTime(),
                request.endTime()
        );

        ScheduleSlot scheduleSlot = new ScheduleSlot();
        scheduleSlot.setSlotCode(request.slotCode());
        scheduleSlot.setWeekday(request.weekday());
        scheduleSlot.setStartTime(request.startTime());
        scheduleSlot.setEndTime(request.endTime());
        scheduleSlot.setNote(request.note());

        ScheduleSlot savedScheduleSlot =
                scheduleSlotRepository.saveAndFlush(scheduleSlot);

        entityManager.refresh(savedScheduleSlot);

        return toResponse(savedScheduleSlot);
    }

    public ScheduleSlotResponse getById(Long id) {
        return toResponse(findScheduleSlot(id));
    }

    public List<ScheduleSlotResponse> getAll() {
        return scheduleSlotRepository
                .findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private ScheduleSlot findScheduleSlot(Long id) {
        return scheduleSlotRepository
                .findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Schedule slot not found with id: " + id
                        )
                );
    }

    private void validateTimeRange(
            java.time.LocalTime startTime,
            java.time.LocalTime endTime
    ) {
        if (!startTime.isBefore(endTime)) {
            throw new InvalidBusinessRuleException(
                    "Start time must be before end time"
            );
        }
    }

    private ScheduleSlotResponse toResponse(
            ScheduleSlot scheduleSlot
    ) {
        return new ScheduleSlotResponse(
                scheduleSlot.getId(),
                scheduleSlot.getSlotCode(),
                scheduleSlot.getWeekday(),
                scheduleSlot.getStartTime(),
                scheduleSlot.getEndTime(),
                scheduleSlot.getNote(),
                scheduleSlot.getCreatedAt(),
                scheduleSlot.getUpdatedAt()
        );
    }
}