CREATE TABLE attendance_records (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    enrollment_id BIGINT NOT NULL,
    attendance_date DATE NOT NULL,
    status VARCHAR(20) NOT NULL,
    note VARCHAR(255),
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6)
        ON UPDATE CURRENT_TIMESTAMP(6),

    CONSTRAINT uq_attendance_enrollment_date
        UNIQUE (enrollment_id, attendance_date),
    CONSTRAINT fk_attendance_enrollment
        FOREIGN KEY (enrollment_id) REFERENCES enrollments(id)
);

CREATE TABLE tuition_payments (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    enrollment_id BIGINT NOT NULL,
    amount DECIMAL(12, 2) NOT NULL,
    paid_at DATETIME(6) NOT NULL,
    payment_method VARCHAR(20) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PAID',
    reference_code VARCHAR(50),
    note VARCHAR(255),
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6)
        ON UPDATE CURRENT_TIMESTAMP(6),

    CONSTRAINT uq_tuition_payment_reference UNIQUE (reference_code),
    CONSTRAINT fk_tuition_payment_enrollment
        FOREIGN KEY (enrollment_id) REFERENCES enrollments(id),
    CONSTRAINT chk_tuition_payment_amount CHECK (amount > 0)
);

CREATE INDEX idx_attendance_date
    ON attendance_records(attendance_date);

CREATE INDEX idx_tuition_payment_paid_at
    ON tuition_payments(paid_at);

CREATE INDEX idx_tuition_payment_enrollment
    ON tuition_payments(enrollment_id);
