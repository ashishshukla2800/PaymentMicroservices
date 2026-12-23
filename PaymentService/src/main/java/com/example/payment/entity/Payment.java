package com.example.payment.entity;

import java.math.BigDecimal;

import com.example.payment.enums.PaymentStatus;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

@Entity
@Table(name ="Payments")
public class Payment {

	@Version
	private Long version;   // @Version field null hone par JPA entity ko new identify karta hai. non null pe identified as existing entity.
	@Id
	private String paymentId;
	private BigDecimal amount;//private double amount;//Main reason: double decimal values ko internally exactly represent nahi kar pata.
	
	@Enumerated(EnumType.STRING)   //Stores enum name as text in the database. Without explicitly specifying STRING, JPA defaults to ordinal storage (0, 1, 2, 3). Ordinal numbers tell position or order (e.g., 1st, 2nd, 3rd).
	private PaymentStatus status;
	
	
	///Add constructors : we need two constructors.
	//1. No-argument constructor
	
	public Payment() {
	}
	
	//2. Parameterized constructor
	
	public Payment(String paymentId, BigDecimal amount, PaymentStatus status) {
	    this.paymentId = paymentId;
	    this.amount = amount;
	    this.status = status;
	}
	
	//Why both?
		//	- JPA requires a no-argument constructor (at least protected visibility).
		//	- The parameterized constructor makes it convenient for us to create Payment objects in our service layer


	///Getters and Setters
	public String getPaymentId() {
		return paymentId;
	}
	
	public void setPaymentId(String paymentId) {
		this.paymentId = paymentId;
	}	
	
	public BigDecimal getAmount() {
		return amount;
	}
	
	public void setAmount(BigDecimal amount) {
		this.amount = amount;
	}
	
	public PaymentStatus getStatus() {
		return status;
	}
	
	public void setStatus(PaymentStatus status) {
		this.status = status;
	}
	
	//Getters allow other classes to read field values.
	//Setters allow controlled modification of field values.
	//JPA/Hibernate can use these properties depending on the entity's access strategy. Since @Id is placed on the field, our entity uses field access by default.


	//Next
	//Instead of allowing unrestricted status modification through a setter, we can eventually create:
	
	public void updateStatus(PaymentStatus newStatus) {
	    // Validate allowed status transition
	    // Update status only if valid
	}

}

///@Entity tells JPA that this class represents a persistent entity.
///@Table specifies the database table.
///@Id identifies the primary key.
///Each Payment object represents a row in the table.

//After double -> Bigdecimal change 
//Object create karte waqt:
/*
 * Payment payment = new Payment(
	    "PAY101",
	    new BigDecimal("1500.00"),
	    PaymentStatus.INITIATED
	);
*/

/*
BigDecimal amount = BigDecimal.valueOf(100.50);

Ye internally double ki decimal string representation ke through BigDecimal create karta hai.

Conceptually:
BigDecimal.valueOf(100.50);

Similar to:
new BigDecimal("100.5");

Important difference:
Constructor / Method	    Behaviour
new BigDecimal("100.50")	String se exact decimal
new BigDecimal(100.50)	    Double ki exact binary value preserve karta hai
BigDecimal.valueOf(100.50)	Double ki canonical string representation use karta hai

Isliye valueOf() direct double constructor se safer hai.

*/

///recommendation for our project:
//- API se amount String/JSON decimal ke form mein aayega, usko BigDecimal mein convert karenge.
//- Hardcoded amounts ke liye new BigDecimal("100.50") use karenge.
//- Existing double value ko convert karna pade toh BigDecimal.valueOf(doubleValue).
