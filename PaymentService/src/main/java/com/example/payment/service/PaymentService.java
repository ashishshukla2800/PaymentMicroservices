/*Layer	             Responsibility
Controller	         HTTP request/response handle karna
Service	             Business logic aur orchestration
Repository	         Database operations
Entity	             Database representation
DTO	                 API data representation
Service layer payment creation ka complete use case coordinate karegi: ID generate karna, status set karna, repository ko call karna aur response prepare karna.
*/
package com.example.payment.service;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.payment.dto.PaymentPatchRequest;
import com.example.payment.dto.PaymentRequest;
import com.example.payment.dto.PaymentResponse;
import com.example.payment.dto.PaymentStatusHistoryResponse;
import com.example.payment.dto.PaymentStatusUpdateRequest;
import com.example.payment.dto.PaymentUpdateRequest;
import com.example.payment.entity.Payment;
import com.example.payment.entity.PaymentStatusHistory;
import com.example.payment.enums.PaymentStatus;
import com.example.payment.exception.PaymentNotFoundException;
import com.example.payment.exception.PaymentOperationNotAllowedException;
import com.example.payment.repository.PaymentRepository;
import com.example.payment.repository.PaymentStatusHistoryRepository;

@Service  ///Spring ko batata hai ki ye class service-layer component hai. Spring ise IoC container mein bean ke roop mein register karega, jise Controller mein constructor injection se use kar sakte hain.
public class PaymentService {//Next step mein isi class mein PaymentRepository inject karenge aur actual createPayment() method implement karenge — UUID generation, Entity creation, database save aur DTO conversion, one step at a time.

	                                                   //We can assign value to a final only once, reassigning not allowed (compile time error) 
	private final PaymentRepository paymentRepository; //Ek repository reference declare kiya.
	private final PaymentStatusHistoryRepository paymentHistoryRepository;  //final ka matlab constructor ke baad is reference ko kisi doosre repository object se reassign nahi kar sakte.    
	public PaymentService(PaymentRepository paymentRepository,PaymentStatusHistoryRepository paymentHistoryRepository) {  // dependency injection through constructor
		this.paymentRepository = paymentRepository;
		this.paymentHistoryRepository = paymentHistoryRepository;
	}
	
//	Ab createPayment() method add karo
	public PaymentResponse createPayment(PaymentRequest request) {
		
	/*	Backend ko ab ye kaam karne hain:
			1. New paymentId generate karna.
			2. Payment Entity create karna.
			3. Amount set karna.
			4. Initial status INITIATED set karna.*/
		
	 // Generate unique payment ID
	    String paymentId = UUID.randomUUID().toString();//Java UUID generate karega aur String mein convert karega, kyunki hamari Entity mein paymentId ka type String hai.
	    
	 // Create Payment Entity
	    Payment payment = new Payment();
	    
	    payment.setPaymentId(paymentId);
	    payment.setAmount(request.getAmount());//Frontend se aaya amount Entity mein copy kar diya.
	    payment.setStatus(PaymentStatus.INITIATED);//Status frontend se nahi le rahe. Backend khud decide kar raha hai ki new payment ka initial status INITIATED hoga.

	    //Next step mein repository se save karenge, phir saved Entity ko PaymentResponse mein convert karenge.
	    
	    Payment savedPayment = paymentRepository.save(payment);
	    
	    PaymentResponse response = new PaymentResponse(
	    		savedPayment.getPaymentId(), 
	    		savedPayment.getAmount(),
	    		savedPayment.getStatus() );
		return response;
		
		/*
	    Ab samjho save() ke andar kya hota hai:
	    1. Service paymentRepository.save(payment) call karti hai.
	    2. Spring Data JPA internally checks whether the entity is new or existing.
	       // If nullable @Version field is present:
	       // null = new entity, non-null = existing entity.
	       // If @Version is absent, Spring Data JPA generally checks the ID.

	    3. For a new entity, EntityManager.persist() is used;
	       for an existing entity, EntityManager.merge() is used.
	       // persist() is used for new entities (INSERT).
	       // merge() copies entity state into a managed entity.
	       // It may result in INSERT or UPDATE depending on DB record existence.

	    4. Hibernate manages the entity in Persistence Context.
	       // SQL executes during flush.

	    5. Saved entity return hoti hai.
	*/		
	}
	
	//Next: GetMapping
	
	public PaymentResponse getPaymentById(String paymentId) {

	    Payment payment = paymentRepository.findById(paymentId)
	            .orElseThrow(() ->
	                    new PaymentNotFoundException(
	                            "Payment not found with id: " + paymentId
	                    )
	            );

	    PaymentResponse response = new PaymentResponse(
	            payment.getPaymentId(),
	            payment.getAmount(),
	            payment.getStatus()
	    );

	    return response;
	}
	
	
	//Next : PUTMapping
	
	@Transactional          //1.Ye poore method ke liye transaction boundary establish karta hai.
	public PaymentResponse updatePayment(
	        String paymentId,
	        PaymentUpdateRequest request) {

	    // Step 1: Fetch existing payment
	    Payment payment = paymentRepository.findById(paymentId) //2.Active transaction mein fetched entity managed hogi.
	            .orElseThrow(() ->
	                    new PaymentNotFoundException(
	                            "Payment not found with id: " + paymentId
	                    )
	            );

	    validateAmountUpdateAllowed(payment); // PUT method mein call business validation method
	    
	    // Step 2: Update payment amount
	    payment.setAmount(request.getAmount());  //3.Hibernate managed entity ka change track karega.
	    
	    /*4. No save() call!

	    Hum jaan-bujhkar paymentRepository.save(payment) nahi likh rahe.

	    Kyunki entity already managed hai. Transaction commit ke waqt Hibernate Dirty Checking ke through UPDATE SQL execute kar sakta hai.*/

	    // Step 3: Convert Entity to Response DTO
	    PaymentResponse response = new PaymentResponse(
	            payment.getPaymentId(),
	            payment.getAmount(),
	            payment.getStatus()
	    );

	    // Step 4: Return response
	    return response;      //5.Database entity directly return nahi kar rahe. Client ko PaymentResponse de rahe hain.
	}
	
	
	//Next : DeleteMapping
	
	@Transactional
	public void deletePayment(String paymentId) {

	    Payment payment = paymentRepository.findById(paymentId)
	            .orElseThrow(() ->
	                    new PaymentNotFoundException(
	                            "Payment not found with id: " + paymentId
	                    )
	            );

	    paymentRepository.delete(payment);
	}
	
	
	//Next : PatchMapping
	
	@Transactional /** Is annotation ka kaam hai method execution ko ek database transaction ke andar rakhna.*/
	public PaymentResponse patchPayment(
	        String paymentId,
	        PaymentPatchRequest request) {

	    // Step 1: Fetch existing payment
	    Payment payment = paymentRepository.findById(paymentId)
	            .orElseThrow(() ->
	                    new PaymentNotFoundException(
	                            "Payment not found with id: " + paymentId
	                    )
	            );

	    validateAmountUpdateAllowed(payment); // PATCH method mein call business validation method
	    
	    // Step 2: Update only the fields provided
	    if (request.getAmount() != null) {
	        payment.setAmount(request.getAmount());
	    }

	    // Step 3: Convert Entity to Response DTO
	    PaymentResponse response = new PaymentResponse(
	            payment.getPaymentId(),
	            payment.getAmount(),
	            payment.getStatus()
	    );

	    return response;
	}
	
	
	
	//Next : PaymentService mein common validation method
	
	private void validateAmountUpdateAllowed(Payment payment) {

    if (payment.getStatus() != PaymentStatus.INITIATED) {

        throw new PaymentOperationNotAllowedException(
                "Amount can only be updated when payment status is INITIATED"
        );
    }

	}
	
	
	//Next : PaymentService mein status transition method
	
	@Transactional
	public PaymentResponse updatePaymentStatus(String paymentId,PaymentStatusUpdateRequest request) {

	    // Step 1: Fetch existing payment
	    Payment payment = paymentRepository.findById(paymentId)
	            .orElseThrow(() ->
	                    new PaymentNotFoundException(
	                            "Payment not found with id: " + paymentId
	                    )
	            );

	    // Step 2: Get requested status
	    PaymentStatus newStatus = request.getStatus();

	  //Old Status capture karna.
	    PaymentStatus oldStatus = payment.getStatus();
	    
	    // Step 3: Validate status transition
	    validateStatusTransition(oldStatus, newStatus);
	    
	    // Step 4: Update status
	    payment.setStatus(newStatus);

	    PaymentStatusHistory history = new PaymentStatusHistory(//History object created
	            UUID.randomUUID().toString(),
	            payment,
	            oldStatus,
	            newStatus,
	            LocalDateTime.now()
	    );
	    //History saved
	    paymentHistoryRepository.save(history);
	    
	    // Step 5: Return response
	    return new PaymentResponse(
	            payment.getPaymentId(),
	            payment.getAmount(),
	            payment.getStatus()
	    );
	}
	
	private void validateStatusTransition(PaymentStatus currentStatus,PaymentStatus newStatus) {

	    boolean isValidTransition =
	            (currentStatus == PaymentStatus.INITIATED
	                    && newStatus == PaymentStatus.PROCESSING)
	            ||
	            (currentStatus == PaymentStatus.PROCESSING
	                    && (newStatus == PaymentStatus.SUCCESS
	                    || newStatus == PaymentStatus.FAILED));

	    if (!isValidTransition) {
	        throw new PaymentOperationNotAllowedException(
	                "Invalid payment status transition: "
	                        + currentStatus + " -> " + newStatus
	        );
	    }
	}
	
//Requirement: Given a paymentId, retrieve all its status history records and convert them into PaymentStatusHistoryResponse objects.
public List<PaymentStatusHistoryResponse> getPaymentStatusHistory(
        String paymentId) {

    // Step 1: Check whether payment exists
    paymentRepository.findById(paymentId)
            .orElseThrow(() ->
                    new PaymentNotFoundException(
                            "Payment not found with id: " + paymentId
                    )
            );

    // Step 2: Fetch history records
    List<PaymentStatusHistory> historyList =
            paymentHistoryRepository
                   //.findByPayment_PaymentId(paymentId);                //no fix order
                     .findByPayment_PaymentIdOrderByChangedAtAsc(paymentId);//fixed order 

    // Step 3: Convert Entity list into Response DTO list
    List<PaymentStatusHistoryResponse> responseList =
            new ArrayList<>();

    for (PaymentStatusHistory history : historyList) {

        PaymentStatusHistoryResponse response =
                new PaymentStatusHistoryResponse(
                        history.getOldStatus(),
                        history.getNewStatus(),
                        history.getChangedAt()
                );

        responseList.add(response);
    }

    return responseList;
}

}
