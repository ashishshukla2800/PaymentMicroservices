package com.example.payment.exception;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.example.payment.dto.PaymentErrorResponse;

@RestControllerAdvice
public class GlobalExceptionHandler {

	@ExceptionHandler(MethodArgumentNotValidException.class)   //Ye batata hai ki jab MethodArgumentNotValidException aaye, toh ye method execute karo.
	ResponseEntity<PaymentErrorResponse> handleValidationException(MethodArgumentNotValidException exception){
		
		Map<String, String> errors = new LinkedHashMap<>();

        exception.getBindingResult().getFieldErrors()  //Ye validation fail hue fields ki details deta hai.(Validation errors collect karna)
                 
        .forEach(error -> {
                	 errors.put(error.getField(), error.getDefaultMessage()); //Field name aur message extract karna//Example: getField() → amount , getDefaultMessage() → Payment amount must be greater than zero
                   });
		
        PaymentErrorResponse errorResponse = new PaymentErrorResponse(HttpStatus.BAD_REQUEST.value(), "Validation failed", errors);
        
        return ResponseEntity.badRequest().body(errorResponse);//Response return krna //Isse HTTP 400 aur hamara custom JSON response return hoga.
	
	}
/*  
Execution flow:
1. Request Controller tak aati hai.
2. @RequestBody JSON ko PaymentRequest mein convert karta hai.
3. @Valid validation trigger karta hai.
4. @DecimalMin fail hota hai.
5. Spring MethodArgumentNotValidException throw karta hai.
6. Controller method ka execution aage nahi badhta.
7. Spring ka exception handling mechanism matching @ExceptionHandler find karta hai.
8. Hamara GlobalExceptionHandler custom JSON response return karta hai.

Important: Validation fail hone par PaymentService.createPayment() call hi nahi hota. Isliye invalid payment database mein save nahi hogi.
*/
	
	//Next : Custom exception handling by GlobalExceptionHandler 

@ExceptionHandler(PaymentNotFoundException.class)
public ResponseEntity<PaymentErrorResponse> handlePaymentNotFoundException(
        PaymentNotFoundException exception) {

    Map<String, String> errors = new LinkedHashMap<>();

    errors.put("paymentId", exception.getMessage());

    PaymentErrorResponse errorResponse = new PaymentErrorResponse(
            HttpStatus.NOT_FOUND.value(),
            "Payment not found",
            errors
    );

    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);

/*
Exception	                      HTTP status	Kab trigger hogi?
MethodArgumentNotValidException	  400	        Request validation fail
PaymentNotFoundException	      404	        Requested payment database mein nahi mili

Ek important distinction:
- 400 Bad Request: Client ne invalid input diya.
- 404 Not Found: Request valid thi, lekin requested resource exist nahi karta.
*/
}
/**
Exception handling ka flow

PaymentService
throw new PaymentNotFoundException(...)
    |
GlobalExceptionHandler
@ExceptionHandler
    |
HTTP 404 + JSON Response

*/

//Notice karo: Ab exception Controller(Validation failed bad_request) se hi nahi, Service layer se bhi throw ho sakti hai(resource not_found). Global handler use centrally handle kar sakta hai.


//Next : Business validation not Bean Validation //Custom business exceptions //HTTP 409 Conflict //status change(update) only allowed if it is INITIATED otherwise exception.

@ExceptionHandler(PaymentOperationNotAllowedException.class)
public ResponseEntity<PaymentErrorResponse>
        handlePaymentOperationNotAllowedException(
                PaymentOperationNotAllowedException exception) {

    Map<String, String> errors = new LinkedHashMap<>();

    errors.put("payment", exception.getMessage());

    PaymentErrorResponse errorResponse =
            new PaymentErrorResponse(
                    HttpStatus.CONFLICT.value(),
                    "Payment operation not allowed",
                    errors
            );

    return ResponseEntity
            .status(HttpStatus.CONFLICT)
            .body(errorResponse);
}
}