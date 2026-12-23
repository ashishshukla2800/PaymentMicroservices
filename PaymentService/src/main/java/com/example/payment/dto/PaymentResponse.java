/*-Create PaymentResponse DTO-
We already created PaymentRequest for incoming data.
Now we need PaymentResponse for outgoing data.

One important design principle:
Request DTO and Response DTO need not contain the same fields.

Because:
'paymentId' backend generate karega.
'status' backend decide karega, initially INITIATED.
'amount' user provide karega.
*/
package com.example.payment.dto;

import java.math.BigDecimal;

import com.example.payment.enums.PaymentStatus;

public class PaymentResponse {

	private String paymentId;
	private BigDecimal amount;
	private PaymentStatus status;
	
	public void PayemntResponse(){
	}
	
	public PaymentResponse(String paymentId, BigDecimal amount, PaymentStatus status) {
		this.paymentId = paymentId;
		this.amount = amount;
		this.status = status;
	}
	
	public String getPaymentId(){
		return paymentId;
	}
	public void setPaymentId(String PaymentId){
		this.paymentId = paymentId;
	}
	public BigDecimal getAmount(){
		return amount;
	}
	public void setAmount(BigDecimal amount){
		this.amount = amount;
	}
	public PaymentStatus getStatus(){
		return status;
	}
	public void setStatus(PaymentStatus status){
		this.status = status;
	}
}
