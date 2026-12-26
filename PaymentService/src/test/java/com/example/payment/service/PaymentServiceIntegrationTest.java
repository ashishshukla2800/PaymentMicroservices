
package com.example.payment.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import com.example.payment.entity.Payment;
import com.example.payment.entity.PaymentStatusHistory;
import com.example.payment.enums.PaymentStatus;
import com.example.payment.exception.PaymentOperationNotAllowedException;
import com.example.payment.repository.PaymentRepository;
import com.example.payment.repository.PaymentStatusHistoryRepository;
import com.example.payment.dto.PaymentStatusUpdateRequest;
import com.example.payment.dto.PaymentResponse;
import com.example.payment.dto.PaymentStatusHistoryResponse;
/** Next: Testing ka next step
    Ab hum Unit Testing se Integration Testing ki taraf badhenge.

*   Abhi tak Mockito se HistoryRepository ka failure simulate kiya tha. Ab hum dono repositories ko real rakhenge aur H2 database mein actual records verify karenge.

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
@SpringBootTest
class PaymentServiceIntegrationTest {

    @Autowired
    private PaymentService paymentService;

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private PaymentStatusHistoryRepository historyRepository;

    /**
    Understand the setup
    Notice:
    - @SpringBootTest loads our actual Spring application.
    - Both repositories are injected using @Autowired.
    - No @MockBean is used.
    - Therefore, actual H2 database operations will happen.
    */

@Test
void shouldSavePaymentAndHistoryInDatabase() {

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

    Payment savedPayment = paymentRepository.findById(paymentId)
            .orElseThrow();

    assertEquals(
            PaymentStatus.PROCESSING,
            savedPayment.getStatus()
    );

    List<PaymentStatusHistory> historyList =
            historyRepository.findByPayment_PaymentIdOrderByChangedAtAsc(
                    paymentId
            );

    assertEquals(1, historyList.size());

    assertEquals(
            PaymentStatus.INITIATED,
            historyList.get(0).getOldStatus()
    );

    assertEquals(
            PaymentStatus.PROCESSING,
            historyList.get(0).getNewStatus()
    );
}

/**
What will this test prove?
It will verify:
1. Payment status actually updated in H2.
2. History record actually inserted in H2.
3. Old status correctly stored.
4. New status correctly stored.
5. Exactly one history record exists for this transition.
*/
/*
Unit test vs Integration test — now practically understood

Test	                        What we verified
PaymentServiceTransactionTest	Mock failure, exception and rollback
PaymentServiceIntegrationTest	Actual payment and history persistence

//Ek subtle point: Mockito test mein humne history failure simulate kiya tha; integration test mein actual successful DB operations verify kiye. Dono complementary tests hain.
*/

/**
Next step — Negative integration test
Ab ek aur test likhenge:

Requirement: Agar payment status transition invalid hai, toh database mein history record insert nahi hona chahiye.

Example:
- Initial status: INITIATED
- Requested status: SUCCESS
- Expected response: Service throws PaymentOperationNotAllowedException
- Expected DB status: INITIATED
- Expected history count: 0
Isse hum business validation aur database state dono verify karenge.
*/

//- assertThrows() — check karta hai ki expected exception throw hui ya nahi.(will use it in our this test)
//- verify() — Mockito se check karta hai ki kisi mocked method ko call kiya gaya ya nahi.
//Hamari PaymentServiceIntegrationTest mein real repositories(@AUTOWIRED) hain, mocks(@MOCKITOBEAN) nahi. Isliye database query karke verify karenge ki history record insert nahi hua.

@Test
void shouldNotUpdatePaymentOrSaveHistoryForInvalidTransition() {

    String paymentId = UUID.randomUUID().toString();

    Payment payment = new Payment(
            paymentId,
            new BigDecimal("1500.00"),
            PaymentStatus.INITIATED
    );

    paymentRepository.save(payment);

    PaymentStatusUpdateRequest request = new PaymentStatusUpdateRequest();
    request.setStatus(PaymentStatus.SUCCESS);

    assertThrows(PaymentOperationNotAllowedException.class, () -> paymentService.updatePaymentStatus(paymentId, request));

    Payment savedPayment = paymentRepository.findById(paymentId).orElseThrow();

    assertEquals(PaymentStatus.INITIATED, savedPayment.getStatus());

    List<PaymentStatusHistory> historyList =
            historyRepository.findByPayment_PaymentIdOrderByChangedAtAsc(paymentId);

    assertEquals(0, historyList.size());
}
/**
Expected result:
1. INITIATED → SUCCESS invalid hai, exception throw hogi.
2. Payment status INITIATED hi rahega.
3. History table mein koi record insert nahi hoga.
*/

//Next: Ek important test case PROCESSING->FAILED

@Test
void shouldUpdatePaymentAndSaveHistoryForValidTransition() {

	// Arrange
    String paymentId = UUID.randomUUID().toString();

    Payment payment = new Payment(
            paymentId,
            new BigDecimal("1500.00"),
            PaymentStatus.PROCESSING
    );

    paymentRepository.save(payment);

    PaymentStatusUpdateRequest requestedStatus = new PaymentStatusUpdateRequest();
    requestedStatus.setStatus(PaymentStatus.FAILED);

    // Act
    PaymentResponse response = paymentService.updatePaymentStatus(paymentId, requestedStatus);


    // Assert
    assertEquals(PaymentStatus.FAILED, response.getStatus());

    Payment savedPayment = paymentRepository.findById(paymentId).orElseThrow();

    assertEquals(PaymentStatus.FAILED, savedPayment.getStatus());

    List<PaymentStatusHistory> historyList = historyRepository.findByPayment_PaymentIdOrderByChangedAtAsc(paymentId);

    assertEquals(1, historyList.size());

    assertEquals(
            PaymentStatus.PROCESSING,
            historyList.get(0).getOldStatus()
    );

    assertEquals(
            PaymentStatus.FAILED,
            historyList.get(0).getNewStatus()
    );
}

//Next: Ek important test case PROCESSING->SUCCESS

@Test
void shouldUpdatePaymentAndSaveHistoryForValidTransitionSUCCESS() {

	// Arrange
  String paymentId = UUID.randomUUID().toString();

  Payment payment = new Payment(
          paymentId,
          new BigDecimal("1500.00"),
          PaymentStatus.PROCESSING
  );

  paymentRepository.save(payment);

  PaymentStatusUpdateRequest requestedStatus = new PaymentStatusUpdateRequest();
  requestedStatus.setStatus(PaymentStatus.SUCCESS);

  // Act
  PaymentResponse response = paymentService.updatePaymentStatus(paymentId, requestedStatus);


  // Assert
  assertEquals(PaymentStatus.SUCCESS, response.getStatus());

  Payment savedPayment = paymentRepository.findById(paymentId).orElseThrow();

  assertEquals(PaymentStatus.SUCCESS, savedPayment.getStatus());

  List<PaymentStatusHistory> historyList = historyRepository.findByPayment_PaymentIdOrderByChangedAtAsc(paymentId);

  assertEquals(1, historyList.size());

  assertEquals(
          PaymentStatus.PROCESSING,
          historyList.get(0).getOldStatus()
  );

  assertEquals(
          PaymentStatus.SUCCESS,
          historyList.get(0).getNewStatus()
  );
}

}
