package com.example.payment.dto;

import java.math.BigDecimal;
import jakarta.validation.constraints.DecimalMin;

public class PaymentPatchRequest {

    @DecimalMin(
        value = "0.01",
        message = "Payment amount must be greater than zero"
    )
    private BigDecimal amount;

    public PaymentPatchRequest() {      //Optional
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
}