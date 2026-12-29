package com.example.payment.dto;

import java.math.BigDecimal;
import jakarta.validation.constraints.DecimalMin;

public class PaymentPatchRequest {

    @DecimalMin(
        value = "0.01",
        message = "Payment amount must be greater than zero"
    )
    private BigDecimal amount;

    public PaymentPatchRequest() {      
    }
    
    public PaymentPatchRequest(BigDecimal amount) {
    	this.amount = amount;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
}