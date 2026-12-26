package com.example.payment.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.payment.entity.PaymentStatusHistory;

public interface PaymentStatusHistoryRepository extends JpaRepository<PaymentStatusHistory, String> {  //"PaymentStatusHistory" = Entity type.  "String" = Primary key type, because our history entity's id is a String.
	
	
	List<PaymentStatusHistory> findByPayment_PaymentId(String PaymentId);  //Rule: findBy + RelationshipField + _ + NestedField. (findBy + <ParentProperty> + _ + <ChildProperty>)

/*	Iska meaning:
		- Payment → history entity ka relationship field.
		- PaymentId → related Payment entity ka primary key field.
		- Spring Data JPA method name se query generate karega.
		
		Conceptually, query kuch aisi hogi : SELECT * FROM payment_status_history WHERE payment_id = ?;
		
		Is method ko manually implement nahi karna hai. Spring Data JPA runtime par implementation provide karega.
*/
	
//	History records ka ordering.
	List<PaymentStatusHistory> findByPayment_PaymentIdOrderByChangedAtAsc(String PaymentId);//Oldest history first

}

