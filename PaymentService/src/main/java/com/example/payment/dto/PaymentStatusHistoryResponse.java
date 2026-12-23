package com.example.payment.dto;

import java.time.LocalDateTime;

import com.example.payment.enums.PaymentStatus;

public class PaymentStatusHistoryResponse {

    private PaymentStatus oldStatus;
    private PaymentStatus newStatus;
    private LocalDateTime changedAt;

    public PaymentStatusHistoryResponse() {
    }

    public PaymentStatusHistoryResponse(
            PaymentStatus oldStatus,
            PaymentStatus newStatus,
            LocalDateTime changedAt) {

        this.oldStatus = oldStatus;
        this.newStatus = newStatus;
        this.changedAt = changedAt;
    }

    public PaymentStatus getOldStatus() {
        return oldStatus;
    }

    public void setOldStatus(PaymentStatus oldStatus) {
        this.oldStatus = oldStatus;
    }

    public PaymentStatus getNewStatus() {
        return newStatus;
    }

    public void setNewStatus(PaymentStatus newStatus) {
        this.newStatus = newStatus;
    }

    public LocalDateTime getChangedAt() {
        return changedAt;
    }

    public void setChangedAt(LocalDateTime changedAt) {
        this.changedAt = changedAt;
    }
}
