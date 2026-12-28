package com.example.payment.dto;

import com.example.payment.enums.PaymentStatus;

import jakarta.validation.constraints.NotNull;

public class PaymentStatusUpdateRequest {

	@NotNull(message = "Payment status is required")
	private PaymentStatus status;
	
	public PaymentStatusUpdateRequest() {}
	
	public PaymentStatusUpdateRequest(PaymentStatus status) {
		this.status = status;
	}

	public PaymentStatus getStatus() {
		return status;
	}
	
	public void setStatus(PaymentStatus status){
		this.status = status;
	}
	
}

/**
important concept samjho:

Amount update aur Status update ko separate APIs kyun rakh rahe hain?

Kyunki dono ki business rules alag hain:
- Amount update → Payment status ke basis par restricted.
- Status update → Allowed transition rules ke basis par controlled.
Isse API design aur service logic clean rahegi.

*/