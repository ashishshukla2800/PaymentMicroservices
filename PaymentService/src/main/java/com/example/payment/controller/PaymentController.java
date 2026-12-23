package com.example.payment.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.payment.dto.PaymentPatchRequest;
import com.example.payment.dto.PaymentRequest;
import com.example.payment.dto.PaymentResponse;
import com.example.payment.dto.PaymentStatusHistoryResponse;
import com.example.payment.dto.PaymentStatusUpdateRequest;
import com.example.payment.dto.PaymentUpdateRequest;
import com.example.payment.service.PaymentService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("payments")
public class PaymentController {

	private final PaymentService paymentService;   //final ka matlab constructor ke baad is reference ko kisi doosre service object se reassign nahi kar sakte.    
	
	public PaymentController(PaymentService paymentService) {
		this.paymentService = paymentService;
	}
	
	@PostMapping
	public ResponseEntity<PaymentResponse> createPayment(@Valid @RequestBody PaymentRequest request){ //@RequestBody : Frontend/Postman se aane wale JSON ko Java PaymentRequest object mein convert karta hai. And @Valid JSON se Java object banne ke baad validation execute karega.
//		public ResponseEntity<String> createPayment(@Valid @RequestBody PaymentRequest request){ 
//		return ResponseEntity.ok("Payment request is valid");  ///ResponseEntity : maan lo payment valid hai. Tum client ko response bhejna chahte ho
		
		PaymentResponse response = paymentService.createPayment(request);
		return ResponseEntity.status(HttpStatus.CREATED).body(response);
	
	/*	ResponseEntity tumhe HTTP response ke 3 parts control karne deta hai:
			1. HTTP status code
			2. Response headers
			3. Response body 
		
		//Uper wale ka response hoga:
			- Status: 200 OK
			- Body: "Payment request is valid"
	*/
	}	
	
	
	//Next: GETMAPPING
		
	@GetMapping("/{paymentId}")
	public ResponseEntity<PaymentResponse> getPaymentById(@PathVariable String paymentId){
			
			PaymentResponse response = paymentService.getPaymentById(paymentId);
			
			return ResponseEntity.ok(response);
			
		}
	
	
	//Next : PUTMapping
		
	@PutMapping("/{paymentId}")
	public ResponseEntity<PaymentResponse> updatePayment(@PathVariable String paymentId,
				                                         @Valid @RequestBody PaymentUpdateRequest request) {

		    PaymentResponse response =
		            paymentService.updatePayment(paymentId, request);

		    return ResponseEntity.ok(response);
		}
	
	//Next : DeleteMapping
	
	@DeleteMapping("/{paymentId}")
	public ResponseEntity<Void> deletePayment(@PathVariable String paymentId) {

	    paymentService.deletePayment(paymentId);

	    return ResponseEntity.noContent().build();
	}
	
	//Next : PatchMapping
	
	@PatchMapping("/{paymentId}")
	public ResponseEntity<PaymentResponse> patchPayment(@PathVariable String paymentId,
	                                                    @Valid @RequestBody PaymentPatchRequest request) {

	    PaymentResponse response =
	            paymentService.patchPayment(paymentId, request);

	    return ResponseEntity.ok(response);
	}
	
	//Next : Status update
	
	@PatchMapping("/{paymentId}/status")
	public ResponseEntity<PaymentResponse> updatePaymentStatus(
	        @PathVariable String paymentId,
	        @Valid @RequestBody PaymentStatusUpdateRequest request) {

	    PaymentResponse response =
	            paymentService.updatePaymentStatus(paymentId, request);

	    return ResponseEntity.ok(response);
	}
	

//Next: Payment Status History / Audit
/**	Ab ek important real-world payment requirement implement karenge.
	Maan lo payment ka status change hua: INITIATED → PROCESSING → SUCCESS
	Humein sirf current status nahi, balki status change ka complete history bhi preserve karna hai.
	
Isse hum seekhenge:
- New JPA Entity banana.
- @ManyToOne relationship samajhna.
- Payment aur history records connect karna.
- Same transaction mein payment update aur history insert karna.
- History fetch karne ke liye GET API banana.

Important: Payment update aur history insert dono ek hi @Transactional method mein honge. Agar history insert fail hua, payment status update bhi rollback hona chahiye.
*/	


//Add GET History API
@GetMapping("/{paymentId}/history")
public ResponseEntity<List<PaymentStatusHistoryResponse>>
        getPaymentStatusHistory(@PathVariable String paymentId) {

    List<PaymentStatusHistoryResponse> response =
            paymentService.getPaymentStatusHistory(paymentId);

    return ResponseEntity.ok(response);
}

	

}
