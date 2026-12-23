package com.example.payment.exception;

public class PaymentOperationNotAllowedException extends RuntimeException {
        
	public PaymentOperationNotAllowedException(String message) {
        super(message);
    }
}

//Ye exception kyun?
//Suppose payment already SUCCESS hai aur client amount update karne ki request karta hai. 
//Request technically valid hai, lekin current business state mein operation allowed nahi hai.
//Is situation ke liye HTTP 409 Conflict suitable response hoga.

//HTTP 409 ka meaning hai:
//Request syntactically aur technically valid hai, lekin resource ki current state ke saath conflict kar rahi hai.

//Agar payment ka status SUCCESS hai — business rule ke according amount update allowed nahi.
//Isliye response hoga:
//409 Conflict
//Interview point: 409 is useful when a request conflicts with the current state of a resource.
/**
{
    "status": 409,
    "message": "Payment operation not allowed",
    "errors": {
        "payment": "Amount can only be updated when payment status is INITIATED"
    }
}
*/