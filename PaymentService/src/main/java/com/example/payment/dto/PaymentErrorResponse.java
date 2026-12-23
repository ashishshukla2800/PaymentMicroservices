package com.example.payment.dto;
//Abhi jab validation fail hoti hai, Spring automatically 400 Bad Request return karta hai. Lekin default error response humare API ke required format jaisa zaroori nahi hai.
//Hum chahte hain ki API consistent JSON response return kare.
/*For example, agar amount negative hai:

Expected response:
{
  "status": 400,
  "message": "Validation failed",
  "errors": {
    "amount": "Payment amount must be greater than zero"
  }
}*/
import java.util.Map;

public class PaymentErrorResponse {

	private int status;
	private String message;
	private Map<String, String> errors; //Yahan Map<String, String> kyun use kiya?

	/*Kyunki validation errors field-wise return karne hain.
    For example:
    {
        "amount"       : "Payment amount must be greater than zero",
        "paymentMethod": "Payment method is required"
    }
    
    Yahan:
    - Key = Field name
    - Value = Validation error message
    Ek request mein multiple validation errors bhi ho sakte hain.
    }
    */
	
	public PaymentErrorResponse() {
	}

	public PaymentErrorResponse(int status, String message,
	                            Map<String, String> errors) {
	    this.status = status;
	    this.message = message;
	    this.errors = errors;
	}
	
	public int getStatus(){
		return status;
	}
	public void setStatus(int status){
		this.status = status;
	}
	public String getMessage() {
		return message;
	}
	public void setMessage(String message){
		this.message = message;
	}
	public Map<String, String> getErrors(){
		return errors;
	}
	public void setErrors() {
		this.errors = errors;
	}
}	