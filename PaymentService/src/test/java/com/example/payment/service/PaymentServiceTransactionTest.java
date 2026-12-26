package com.example.payment.service;
/**Next: Actual rollback test
Ab hum apne existing PaymentService mein controlled failure simulate karenge.

Is baar ek fresh payment use karenge:
- Initial status: INITIATED
- Requested status: PROCESSING
- Payment update execute hoga.
- History save par deliberately exception throw karenge.
- Database verify karenge ki status INITIATED hi hai aur history record nahi bana.
Lekin production code mein artificial exception nahi chhodenge. Testing ke liye Mockito use karna zyada clean rahega.

Next step: Pehle JUnit 5 aur Mockito se ek focused service test likhenge. Isse rollback bhi verify hoga aur tum real project testing bhi seekhoge.*/

/**
 * Today: Transaction Rollback — Practical verification
Pehle ek quick revision:

Hamare updatePaymentStatus() method mein:
1. Payment fetch hota hai.
2. Old status capture hota hai.
3. New status validate hota hai.
4. Payment status update hota hai.
5. History record insert hota hai.
Ye dono database operations @Transactional ke andar hain.
Step 1 — Ek failure scenario imagine karo
Suppose:
- Payment status initially INITIATED hai.
- New status PROCESSING hai.
- payment.setStatus(PROCESSING) execute ho gaya.
- Lekin paymentStatusHistoryRepository.save(history) par RuntimeException aa gaya.
Expected transaction behaviour

Rollback
- Payment status remains INITIATED.
- No new history record is committed.


Why? Because the transaction has not committed yet (Payment status update: PROCESSING (Executed, not committed yet)). 
Spring sees the unchecked exception and rolls back the transaction.
 * 
 * 
 * */
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import java.math.BigDecimal;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
//import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import com.example.payment.dto.PaymentResponse;
import com.example.payment.dto.PaymentStatusUpdateRequest;
import com.example.payment.entity.Payment;
import com.example.payment.entity.PaymentStatusHistory;
import com.example.payment.enums.PaymentStatus;
import com.example.payment.repository.PaymentRepository;
import com.example.payment.repository.PaymentStatusHistoryRepository;

@SpringBootTest
class PaymentServiceTransactionTest {

    @Autowired
    private PaymentService paymentService;

    @Autowired
    private PaymentRepository paymentRepository;

    @MockitoBean //@MockBean
    private PaymentStatusHistoryRepository historyRepository;

    @Test
    void shouldRollbackPaymentUpdateWhenHistorySaveFails() {
        // Test implementation will come next
    	//Next step mein hum test data create karenge, mock failure configure karenge aur actual rollback verify karenge.
    	    
    	    // 1. Create a fresh payment
    	    String paymentId = UUID.randomUUID().toString();

    	    Payment payment = new Payment(
    	            paymentId,
    	            new BigDecimal("1500.00"),
    	            PaymentStatus.INITIATED
    	    );

    	    paymentRepository.save(payment); //Payment actually H2 database mein save hoga. Initial status INITIATED hai. So Its Real database record. 

    	    // 2. Prepare status update request
    	    PaymentStatusUpdateRequest request = new PaymentStatusUpdateRequest();

    	    request.setStatus(PaymentStatus.PROCESSING); //Hum service ko status update karne ke liye request denge.

    	    // 3. Simulate history repository failure (Jab bhi service historyRepository.save() call karegi, Mockito deliberately RuntimeException throw karega.)
    	    doThrow(new RuntimeException("Simulated history save failure"))
    	            .when(historyRepository)
    	            .save(any(PaymentStatusHistory.class));//any means kisi bhi PaymentStatusHistory object ke saath save call aaye to (deliberately RuntimeException).

    	    // Remaining assertions will come next...
    	    // Next step mein hum exception assert karenge aur database se verify karenge ki payment status rollback hokar INITIATED hi hai.
    	 
    	    // 4. Call service and expect RuntimeException
    	    RuntimeException exception = assertThrows(RuntimeException.class, () -> paymentService.updatePaymentStatus(paymentId, request)); 

    	    assertEquals("Simulated history save failure", exception.getMessage()); //First assertion: Verify karta hai ki service call se expected exception propagate hua.

    	    // 5. Fetch payment again from database
    	    Payment updatedPayment = paymentRepository.findById(paymentId).orElseThrow();

    	    // 6. Verify rollback
    	    assertEquals(PaymentStatus.INITIATED, updatedPayment.getStatus()); ///Second assertion: Ye actual rollback test hai!  Hum database se payment dobara fetch kar rahe hain. Agar transaction rollback successful hua, toh status INITIATED hi milega, PROCESSING nahi.
         }

/**Step 2 — Understand the testing approach
Is test mein hum Spring Boot + real H2 database + Mockito use karenge.

Ek important distinction:
- PaymentRepository → Real repository, actual H2 database.
- PaymentStatusHistoryRepository → Mock repository, jahan hum failure simulate karenge.
- PaymentService → Real service, actual @Transactional behaviour ke saath.

Isse hum verify kar sakte hain ki payment update rollback hota hai ya nahi.*/

    
/*Understand three important annotations
Annotation	Purpose
@SpringBootTest	Loads Spring application context
@Autowired	Injects actual Spring-managed beans
@MockBean	Replaces the real repository bean with a Mockito mock
@MockBean is available in many Spring Boot 3 versions, although it is deprecated in newer Spring Boot versions in favour of Spring Framework's @MockitoBean. We can check your exact version if needed.*/

/*
   doThrow() — failure simulate karna.
   assertThrows() + assertEquals() — exception aur database state verify karna.
*/   


/**Ek important clarification: History repository mock tha, isliye humne real history-table insertion test nahi kiya. Humne specifically verify kiya ki history save fail hone par Payment update rollback hota hai.

Next step -

Ab hum isi test ko thoda improve karenge aur testing ka ek important pattern seekhenge:

Arrange → Act → Assert (AAA)

Phir successful status update ka test likhenge, jisme verify karenge ki:
- Payment status PROCESSING ho.
- History repository ko exactly once call kiya gaya ho.
Isse tum failure testing ke saath positive unit testing bhi seekhoge. 👍
*/
    
/*
    Step 1 — Understand Arrange, Act, Assert (AAA)
    JUnit test likhne ka ek common structure hai:
    
    1. Arrange:
    Test data prepare karna, dependencies configure karna.

    2. Act:
    Jis method ko test karna hai, usko call karna.

    3. Assert:
    Expected result verify karna.

    Hamare successful test mein:
    
    - Arrange: Payment create karenge, status update request banayenge.
    - Act: updatePaymentStatus() call karenge.
    - Assert: New status aur history save call verify karenge.

*/    


@Test
void shouldUpdatePaymentAndSaveHistorySuccessfully() {

    // Arrange

    String paymentId = UUID.randomUUID().toString();

    Payment payment = new Payment(
            paymentId,
            new BigDecimal("1500.00"),
            PaymentStatus.INITIATED
    );

    paymentRepository.save(payment);

    PaymentStatusUpdateRequest request =
            new PaymentStatusUpdateRequest();

    request.setStatus(PaymentStatus.PROCESSING);


    // Act

    PaymentResponse response =
            paymentService.updatePaymentStatus(paymentId, request);


    // Assert

    assertEquals(
            PaymentStatus.PROCESSING,
            response.getStatus()
    );

    //// Database verification
    Payment updatedPayment = paymentRepository.findById(paymentId)
            .orElseThrow();

    assertEquals(
            PaymentStatus.PROCESSING,
            updatedPayment.getStatus()
    );

    //// Mockito verification
    verify(historyRepository, times(1))             
            .save(any(PaymentStatusHistory.class)); //Meaning: Verify karo ki save() exactly once call hua. times(1) Mockito ko batata hai ki expected invocation count 1 hai.
}

/*
 * Ek important observation: Pehle test mein history save fail hota hai, doosre mein save successfully call hota hai. Dono milkar business operation ke success aur failure paths cover karte hain.
*/

/**

Remember this simple difference
- assert (assertEqual, assertThrow)  = Result check karna. (JUnit 5)  ex. assertEquals("Simulated history save failure", exception.getMessage()); matlab Exception ka message expected message ke equal hai? And assertThrows(...) matlab Expected exception throw hua?
- verify                             = Mock object ke saath interaction check karna.  (Mockito)   ex Repository method kitni baar call hua?  matlab save() kitni baar call hua ?


Mockito verify aur database verification alag hain.
- Mockito verify: Method call hua ya nahi?
- Database verification: Data actually persist hua ya nahi?
Hamare successful test mein PaymentRepository real hai, isliye Payment ka database state bhi verify hua. Lekin HistoryRepository mock hai, toh actual history table mein record insert nahi hua.

Ye distinction real projects mein kaafi important hai.

*/

/**
 * Ab dono ko separately samjho.
1. Mockito verify — sirf method call check karta hai
Hamare test mein:
@MockBean
private PaymentStatusHistoryRepository historyRepository;


Iska matlab Spring ne actual HistoryRepository ki jagah Mockito mock provide kiya.

Jab service mein ye line execute hui:
paymentStatusHistoryRepository.save(history);

Toh actual database mein INSERT execute nahi hua.

Mockito ne bas method call record kar liya.

Phir humne likha:
verify(historyRepository, times(1))
        .save(any(PaymentStatusHistory.class));

Iska matlab:

Kya service ne history repository ka save method exactly ek baar call kiya?

Agar haan, assertion pass.
Mockito verification
Service → Mock HistoryRepository → save() called once.

Actual history table mein INSERT nahi hua.

2. Database verification — actual data check karta hai
Ab ye code dekho:
Payment updatedPayment = paymentRepository.findById(paymentId)
        .orElseThrow();

assertEquals(
        PaymentStatus.PROCESSING,
        updatedPayment.getStatus()
);


Hamare test mein PaymentRepository mock nahi tha.
@Autowired
private PaymentRepository paymentRepository;


Isliye:
- Actual PaymentRepository use hua.
- Actual H2 database se record fetch hua.
- Humne database mein saved status verify kiya.
Database verification
Service → Real PaymentRepository → H2 Database.

SELECT ke through actual saved status verify hua.
*/

/*
Ab tum ye difference samajh gaye:
- @MockBean → Mock object, method invocation verify kar sakte hain.
- @Autowired → Actual Spring bean, database operations execute honge (provided transaction commits).
Next hum isi understanding ko use karke Integration Testing seekhenge, jahan Payment aur History dono actual database mein save honge. 👍 */

/*
 * Next: Testing ka next step
   Ab hum Unit Testing se Integration Testing ki taraf badhenge.

*  Abhi tak Mockito se HistoryRepository ka failure simulate kiya tha. Ab hum dono repositories ko real rakhenge aur H2 database mein actual records verify karenge.

*Step 1 — Unit Test vs Integration Test

Hamare existing test aur naye test ka difference:

	                          Existing test	        New test
PaymentRepository	          Real	                Real
HistoryRepository	          Mock	                Real
Database	                  H2	                H2
Actual history INSERT	      No	                Yes
Purpose	                      Failure simulation	End-to-end persistence verification
*
*/
}    