package com.example.payment.exception;
//custom exception
public class PaymentNotFoundException extends RuntimeException {

	public PaymentNotFoundException(String message){
		super(message);
	}
}

//Spring transactions ka ek important default rule hai: RuntimeException aur Error par transaction rollback hota hai; 
//checked exceptions par by default nahi.
//Hum is concept ko aage transactions ke practical implementation se connect karenge.
/*

Yahan:
- extends RuntimeException — unchecked exception.
- super(message) — parent exception ko message pass karta hai.
- Hum jab chahein ye exception throw kar sakte hain:
throw new PaymentNotFoundException("Payment not found");

*/