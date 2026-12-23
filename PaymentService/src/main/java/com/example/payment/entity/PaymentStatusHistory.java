package com.example.payment.entity;
import java.time.LocalDateTime;
import jakarta.persistence.*;
import com.example.payment.enums.PaymentStatus;
/**
 * Ab aage ka project sequence
1. Payment status history entity and relationship.
2. History repository.
3. Update updatePaymentStatus() so payment update + history insert happen in one transaction.
4. GET API to retrieve a payment's complete status history.
5. Test rollback behaviour.
6. Then add JUnit 5 + Mockito tests for our service logic.
Uske baad performance, indexing, logging/metrics, and Java interview revision
 */

@Entity
@Table(name = "payment_status_history")
public class PaymentStatusHistory {

    @Id
    private String id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "payment_id", nullable = false)
    private Payment payment;

    @Enumerated(EnumType.STRING)
    private PaymentStatus oldStatus;

    @Enumerated(EnumType.STRING)
    private PaymentStatus newStatus;

    private LocalDateTime changedAt;

    public PaymentStatusHistory() {
    }

    public PaymentStatusHistory(
            String id,
            Payment payment,
            PaymentStatus oldStatus,
            PaymentStatus newStatus,
            LocalDateTime changedAt) {
        this.id = id;
        this.payment = payment;
        this.oldStatus = oldStatus;
        this.newStatus = newStatus;
        this.changedAt = changedAt;
    }

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public Payment getPayment() {
		return payment;
	}

	public void setPayment(Payment payment) {
		this.payment = payment;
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
	
/**
 * 
 * Step 1 — Design PaymentStatusHistory
Pehle samjho relationship kya hogi:

payments table

One payment record
payment_id (Primary Key)
amount
status
|
One-to-Many
|
payment_status_history table

Multiple history records for one payment
id (Primary Key)
payment_id (Foreign Key)
old_status
new_status
changed_at

For example, one payment can have multiple history entries:
- INITIATED → PROCESSING
- PROCESSING → SUCCESS
Technically, each history record points to one Payment, so our first relationship will be @ManyToOne.
Why @ManyToOne?
Because:
- One Payment can have many history records.
- Each history record belongs to one Payment.
- payment_id in the history table will be the foreign key.
We will initially use a unidirectional relationship. No need to add @OneToMany inside Payment yet./
 */
/*
A few things to understand:
- @ManyToOne: multiple history records can refer to the same Payment.
- @JoinColumn: tells JPA which column stores the foreign key.
- FetchType.LAZY: Payment details won't be loaded automatically just because we fetch a history record.
- @Enumerated(EnumType.STRING): stores readable status values instead of enum ordinal numbers.
- LocalDateTime: stores when the status changed. We'll assign the timestamp in our service.
- id: we'll generate a UUID for each history record, just as we do for Payment.
*/