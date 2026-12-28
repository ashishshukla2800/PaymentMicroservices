package com.example.payment.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.payment.dto.PaymentPatchRequest;
import com.example.payment.dto.PaymentRequest;
import com.example.payment.dto.PaymentResponse;
import com.example.payment.dto.PaymentStatusUpdateRequest;
import com.example.payment.dto.PaymentUpdateRequest;
import com.example.payment.entity.Payment;
import com.example.payment.entity.PaymentStatusHistory;
import com.example.payment.enums.PaymentStatus;
import com.example.payment.exception.PaymentNotFoundException;
import com.example.payment.exception.PaymentOperationNotAllowedException;
/*
 * PaymentServiceTransactionTest - Ye Spring Boot test with partial mocking tha. pure unit testing nahi thi kyunki Spring context aur real database involved the..PaymentService,PaymentRepository real and PaymentStatusHistoryRepository mocked tha.
 * PaymentServiceIntegrationTest - PaymentService,PaymentRepository,PaymentStatusHistoryRepository real,H2 database real
   Ye proper Integration Test tha.

*Ab jo karne ja rahe hain: Pure Unit Test
Component	                    Unit Test
PaymentService	                Real
PaymentRepository	            Mock
PaymentStatusHistoryRepository	Mock
Spring Context	                Not loaded
H2 Database	                    Not used

Important distinction
Mockito ka use hona automatically kisi test ko Unit Test nahi banata. Test ka scope aur dependencies matter karte hain.
*/
/**
Ab hum Mockito Unit Testing start karte hain.

Abhi tak humne @SpringBootTest ke through real Spring context aur H2 database use kiya tha. Ab hum Service class ko independently test karenge.

Step 1: Unit Testing vs Integration Testing
Unit Testing	                                    Integration Testing
Ek class/method ko independently test karte hain	Multiple components ko saath test karte hain
Dependencies mock hoti hain	                        Usually real dependencies use hoti hain
Fast execution	                                    Comparatively slower
Mockito commonly used	                            Spring Boot + H2 commonly used
Example:
- Unit test: PaymentService ko test karenge, repositories mock hongi.
- Integration test: PaymentService + Repository + H2 DB saath test honge.
*/
import com.example.payment.repository.PaymentRepository;
import com.example.payment.repository.PaymentStatusHistoryRepository;

@ExtendWith(MockitoExtension.class)
class PaymentServiceUnitTest {

    @Mock
    private PaymentRepository paymentRepository;

    @Mock
    private PaymentStatusHistoryRepository historyRepository;

    @InjectMocks
    private PaymentService paymentService;

/** - @Mock: Fake repository object create karega. Actual database call nahi hogi.
    - @InjectMocks: Mockito mocked repositories ko PaymentService ke constructor mein inject karega.
    - @ExtendWith(MockitoExtension.class): JUnit 5 ke saath Mockito integration enable karega.
*/
/*  JUnit test execute karta hai, Mockito(mocking framwork) dependencies ko mock karne mein help karta hai. 
    
    JUnit provide karta hai:
    	- @Test — method ko test case identify karta hai.
    	- @BeforeEach — har test se pehle execute hota hai.
    	- assertEquals() — expected aur actual result compare karta hai.
    	- assertThrows() — expected exception check karta hai.
    	
    Mockito provide karta hai:
    	- @Mock        -Isse fake repository object milega, actual database access nahi hoga. @Mock se fake repository objects create honge.
    	- @InjectMocks -Mockito @InjectMocks ke through dependencies inject karta hai.  @InjectMocks se actual PaymentService object create hoga. Conceptually Mockito internally ye karega: paymentService = new PaymentService(paymentRepository, historyRepository); yha PaymentService real object hai.
    	- when().thenReturn()
    	- verify()	

    Lekin Mockito ko JUnit 5 ke saath integrate karna padta hai. Isliye @ExtendWith(MockitoExtension.class).
    
    Ek important baat: JUnit 5 ke bina bhi Mockito use ho sakta hai, aur Mockito ke bina bhi JUnit tests likh sakte hain. Dono independent libraries hain, lekin unit testing mein aksar saath use hote hain.
*/
    
    
    //Ab first unit test likhte hain.
    /**
    Step 3: First test requirement
    Requirement: Agar payment ID exist karti hai, toh getPaymentById() correct payment response return kare.

    Expected:
    - Repository findById() mock payment return kare.
    - Service correct PaymentResponse return kare.
    - Response mein payment ID, amount aur status correct hon.
    
    Tumhara task: Pehle test ka Arrange–Act–Assert structure khud likho.

    Hint: Mockito ka when(...).thenReturn(...) use karna hai.

    Abhi sirf ye ek test karenge. Isse samajh aayega ki Mockito real database ke bina Service ko kaise test karta hai. */
    
    @Test
    void shouldReturnPaymentWhenPaymentExists() {

        // Arrange
        String paymentId = "PAY-101";

        Payment payment = new Payment(
                paymentId,
                new BigDecimal("1500.00"),
                PaymentStatus.INITIATED
        );

        // TODO: Mock repository response configure karo
        when(paymentRepository.findById(paymentId)).thenReturn(Optional.of(payment));//Iska meaning:Jab paymentRepository.findById(paymentId) call ho,Toh actual database hit mat karo,Optional.of(payment) return kar do.

        // Act
        PaymentResponse response = paymentService.getPaymentById(paymentId);

        // Assert
        assertEquals(paymentId, response.getPaymentId());
        assertEquals(new BigDecimal("1500.00"), response.getAmount());
        assertEquals(PaymentStatus.INITIATED, response.getStatus());
    }
    
    
    // Jab payment nahi milti, repository empty Optional return karegi. Aur hamare PaymentService.getPaymentById() mein : PaymentNotFoundExceptionthrow hogi.
    // 'Payment Not Found' test
    @Test     
    void shouldThrowExceptionWhenPaymentDoesNotExist() {

        // Arrange
        String paymentId = "INVALID-101";

        // TODO: Mock repository to return Optional.empty()
        when(paymentRepository.findById(paymentId)).thenReturn(Optional.empty()); // Matlab jab Service is mock repository ko call karegi, Mockito predefined Payment return karega.

        // Act & Assert
        // TODO: Use assertThrows()
        assertThrows(PaymentNotFoundException.class, ()->paymentService.getPaymentById(paymentId));
        
        //assertThrows() ke andar hum actual service method call kar rahe hain.
        /**Execution flow:
        	1. Service getPaymentById() execute karegi.
        	2. Repository mock Optional.empty() return karega.
        	3. Service ka orElseThrow() execute hoga.
        	4. PaymentNotFoundException throw hogi.
        	5. assertThrows() verify karega ki expected exception aayi.*/
        
        /*******************************************************************************************************
        Excellent! 👍 Ab tak humne getPaymentById() ke dono scenarios cover kar liye:
        	- Payment exists → correct response.
        	- Payment does not exist → PaymentNotFoundException.
        	
        	Next: Mockito verify()
        	
        	Ab samjhenge ki verify() ka actual use kya hai.
        	Requirement:
        	Jab user kisi existing Payment ko retrieve karta hai, toh Service ko repository ka findById() method exactly once call karna chahiye.

        	Hum already response test kar chuke hain. Ab repository interaction verify karenge.
        	Apne first test ke end mein ye line add karo:
        	verify(paymentRepository, times(1)).findById(paymentId);
        */
        verify(paymentRepository, times(1)).findById(paymentId);    //Mockito essentially poochta hai:"Kya is test execution ke dauraan paymentRepository.findById(paymentId) exactly ek baar call hua tha?" Agar haan, test pass. Agar zero ya do baar call hua, test fail.
        
       /* Iska meaning
        * 
        - verify()            — check karta hai ki mock method call hua ya nahi.
        - times(1)            — exactly ek baar call hua.
        - findById(paymentId) — specified ID ke saath call hua.
        
        Important distinction:
        assertEquals(PaymentStatus.INITIATED, response.getStatus()); //Ye business result verify karta hai.
        verify(paymentRepository, times(1)).findById(paymentId);     //Ye dependency interaction verify karta hai.

        Dono ka purpose alag hai.*/
        
        /*
        1. when().thenReturn() — mock method ka expected response configure karna.
        2. assertThrows() — expected exception verify karna.
        3. verify() — mock dependency ke method calls verify karna.
        */
    }
    
    
    /**
    Next Test : Is test mein ek naya Mockito concept aayega: ArgumentCaptor(argument ki property(like status(initiated, processing etc.)for Payment object) verify karte hain isse.).
    
    Requirement: User valid amount ke saath payment create karta hai.

    Expected:
    1. Service new Payment object create kare.
    2. UUID generate ho.
    3. Status INITIATED ho.
    4. Repository ka save() exactly once call ho.
    5. Correct PaymentResponse return ho.
    */
    
    
    /**Step 1: Test skeleton : Apne PaymentServiceUnitTest mein ye test add karo: to test createPayment() */
    @Test
    void shouldCreatePaymentSuccessfully() {

        // Arrange
        PaymentRequest request = new PaymentRequest();
        request.setAmount(new BigDecimal("1500.00"));

        when(paymentRepository.save(any(Payment.class))).thenAnswer(invocation->invocation.getArgument(0));//meaning:Jab save() call hoga,Mockito usmein pass kiya gaya Payment object capture karega,Aur wahi object return kar dega..
        // Act
        PaymentResponse response = paymentService.createPayment(request);

        // Assert
        assertNotNull(response);
        assertNotNull(response.getPaymentId());
        assertEquals(new BigDecimal("1500.00"), response.getAmount());
        assertEquals(PaymentStatus.INITIATED, response.getStatus());

        // TODO: Verify repository save() and capture Payment object (// Verify - Repository interaction and captured object). Ye mock repository ko return value nahi deta ,Isliye humein when().thenAnswer() separately configure karna pada.
        ArgumentCaptor<Payment> captor = ArgumentCaptor.forClass(Payment.class);
        
        verify(paymentRepository).save(captor.capture());  //Ye by default times(1) ke equivalent hai.So we can say (verify(paymentRepository, times(1)).save(captor.capture()); as well.
        
        Payment savedPayment = captor.getValue();
        
        assertNotNull(savedPayment.getPaymentId());
        assertEquals(PaymentStatus.INITIATED, savedPayment.getStatus());
        assertEquals(new BigDecimal("1500.00"), savedPayment.getAmount());
       
    }

    /*
    Step 2: Tumhara task
    TODO ke liye ArgumentCaptor use karke verify karo:
    - save() exactly once call hua.
    - Captured Payment ka status INITIATED hai.
    - Captured Payment ka amount 1500.00 hai.
    Hint:
    ArgumentCaptor<Payment> captor =
            ArgumentCaptor.forClass(Payment.class);
    */
    
    /*
    Ek important concept: ArgumentCaptor
    Iska execution flow:
    1. verify() checks that save() was called.
    2. capture() captures the actual Payment object passed to save().
    3. getValue() retrieves that captured object.
    4. assertEquals() checks its internal field values.
    */
    
    
    /**Next Test: Repository save failure
    Requirement: Payment create karte waqt repository ka save() method RuntimeException throw karta hai.

    Expected:
    - PaymentService exception propagate kare.
    - PaymentResponse return nahi hona chahiye.
    */
    //Test skeleton:
    @Test
    void shouldThrowExceptionWhenPaymentSaveFails() {

        // Arrange
        PaymentRequest request = new PaymentRequest();
        request.setAmount(new BigDecimal("1500.00"));

        // TODO: Configure save() to throw RuntimeException
        when(paymentRepository.save(any(Payment.class)))
        .thenThrow(new RuntimeException("Database error"));

        // Act & Assert
        // TODO: Use assertThrows()
        assertThrows(RuntimeException.class,
                () -> paymentService.createPayment(request));

    
    /*Hint 1 – Mockito:
    when(paymentRepository.save(any(Payment.class)))
            .thenThrow(new RuntimeException("Database error"));

    Hint 2 – JUnit:
    assertThrows(RuntimeException.class,
            () -> paymentService.createPayment(request));

    Dono ko combine karke test complete karo. Phir code share karna; main review karunga.*/
    }

    
    /**
    Next: updatePayment() Unit Testing
    Business requirement:

    Existing payment ka amount update karna allowed hai, lekin sirf jab status INITIATED ho.

    Hum do scenarios test karenge:
    1. Payment INITIATED hai → amount successfully update hona chahiye.
    2. Payment PROCESSING hai → PaymentOperationNotAllowedException throw honi chahiye.
    */
 
    /*
    Test 1 – Successful amount update
    Requirement: Existing payment ka status INITIATED hai aur user amount ₹1500 se ₹2000 karna chahta hai.

    Expected:
    - Response amount ₹2000 ho.
    - Original Payment object ka amount ₹2000 ho.
    - Repository findById() exactly once call ho.
    - Repository save() call nahi hona chahiye.
    */
    //Test skeleton:
    @Test
    void shouldUpdatePaymentAmountSuccessfully() {

        // Arrange
        String paymentId = "PAY-101";

        Payment payment = new Payment(
                paymentId,
                new BigDecimal("1500.00"),
                PaymentStatus.INITIATED
        );

        PaymentUpdateRequest request = new PaymentUpdateRequest();
        request.setAmount(new BigDecimal("2000.00"));

        // TODO: Mock findById() to return existing payment
        when(paymentRepository.findById(paymentId)).thenReturn(Optional.of(payment));

        // Act
        PaymentResponse response =
                paymentService.updatePayment(paymentId, request);

        // Assert
        // TODO: Verify response amount
        assertEquals(new BigDecimal("2000.00"), response.getAmount());//// Assert response
        // TODO: Verify original payment amount
        assertEquals(new BigDecimal("2000.00"), payment.getAmount());//// Assert original entity object
        // TODO: Verify findById() called once
        verify(paymentRepository,times(1)).findById(paymentId); //// Verify repository interaction
        // TODO: Verify save() was never called
        verify(paymentRepository, never()).save(any(Payment.class));//// Verify save() was never called

    
    /*
    Tumhare hints
    - when().thenReturn(Optional.of(payment))
    - assertEquals()
    - verify(paymentRepository, times(1))
    - verify(paymentRepository, never()).save(any(Payment.class))
    Ab tum ise complete karo. Ek baar ye green ho gaya toh invalid status scenario lenge.
    */

    //Excellent! 👍 updatePayment() ka happy-path unit test green.
    }
    
    
    ///next task: updatePayment() ka negative test — jab Payment status PROCESSING ho, toh amount update nahi hona chahiye aur PaymentOperationNotAllowedException throw honi chahiye.

    //Next: Negative test – Payment status PROCESSING
    /*
    Business requirement: Payment already PROCESSING status mein hai. User amount update karne ki request karta hai.

    Expected:
    1. PaymentOperationNotAllowedException throw ho.
    2. Payment amount unchanged rahe.
    3. Repository findById() exactly once call ho.
    4. Repository save() call na ho.
    */
    //Test skeleton
    @Test
    void shouldThrowExceptionWhenUpdatingPaymentAmountInProcessingStatus() {

        // Arrange
        String paymentId = "PAY-102";

        Payment payment = new Payment(
                paymentId,
                new BigDecimal("1500.00"),
                PaymentStatus.PROCESSING
        );

        PaymentUpdateRequest request = new PaymentUpdateRequest();
        request.setAmount(new BigDecimal("2000.00"));

        // TODO: Mock findById()
        when(paymentRepository.findById(paymentId)).thenReturn(Optional.of(payment));

        // Act & Assert
        // TODO: Use assertThrows()
        assertThrows(PaymentOperationNotAllowedException.class, ()->paymentService.updatePayment(paymentId, request));

        // TODO: Verify original amount unchanged
        assertEquals(new BigDecimal("1500.00"), payment.getAmount());
        
        // TODO: Verify findById() exactly once call
        verify(paymentRepository, times(1)).findById(paymentId);

        // TODO: Verify repository interactions 
        verify(paymentRepository, never()).save(any(Payment.class));


    /**
    Hint: Is baar ArgumentCaptor ki zaroorat nahi hai. Hum original payment object ka amount directly check kar sakte hain.

    Tum complete karo. 😊 
    */
    
    }
    
    
    //Next: patchPayment() Unit Testing
    //PATCH – Test 1: Amount successfully update
    /*Scenario: (in short)
    	- Existing amount: ₹1500
    	- Status: INITIATED
    	- Request amount: ₹2000
    	Expected: Amount update hokar ₹2000 ho.
    	
First scenario – Successful PATCH (in detail)

Requirement:
- Existing Payment amount ₹1500 hai.
- User PATCH request mein amount ₹2000 bhejta hai.
- Payment status INITIATED hai.
Expected:
1. Amount ₹2000 ho.
2. Response mein updated amount aaye.
3. Repository findById() once call ho.
4. Repository save() call na ho, agar tumhari implementation dirty checking use karti hai.
    */
    //Test skeleton
    @Test
    void shouldPatchPaymentAmountSuccessfully() {

        // Arrange
        String paymentId = "PAY-103";

        Payment payment = new Payment(
                paymentId,
                new BigDecimal("1500.00"),
                PaymentStatus.INITIATED
        );

        PaymentPatchRequest request = new PaymentPatchRequest();
        request.setAmount(new BigDecimal("2000.00"));

        // TODO: Mock findById()
        when(paymentRepository.findById(paymentId)).thenReturn(Optional.of(payment));

        // Act
        PaymentResponse response =
                paymentService.patchPayment(paymentId, request);

        // Assert
        // TODO: Verify response amount
        assertEquals(new BigDecimal("2000.00"), response.getAmount());
        // TODO: Verify original payment amount
        assertEquals(new BigDecimal("2000.00"), payment.getAmount());        
        // TODO: Verify findById() called once
        verify(paymentRepository, times(1)).findById(paymentId);
        // TODO: Verify save() was never called
        verify(paymentRepository, never()).save(any(Payment.class));
    }
    
    /**
    Ab actual partial update scenario
    Ab ek important test likhenge jisme request mein amount null hoga.

    Requirement:
    - Existing Payment amount = ₹1500
    - Request amount = null
    - Status = INITIATED
    Expected:
    - Response amount ₹1500 hi rahe.
    - Original Payment amount ₹1500 hi rahe.
    - findById() once call ho.
    - save() call na ho.
    */
    //Test skeleton
    @Test
    void shouldKeepExistingAmountWhenPatchAmountIsNull() {

        // Arrange
        String paymentId = "PAY-104";

        Payment payment = new Payment(
                paymentId,
                new BigDecimal("1500.00"),
                PaymentStatus.INITIATED
        );

        PaymentPatchRequest request = new PaymentPatchRequest();

        // TODO: Mock findById()
        when(paymentRepository.findById(paymentId)).thenReturn(Optional.of(payment));


        // Act
        PaymentResponse response =
                paymentService.patchPayment(paymentId, request);

        // Assert
        // TODO: Verify response amount remains 1500
        assertEquals(new BigDecimal("1500.00"), response.getAmount());
        // TODO: Verify original payment amount remains 1500
        assertEquals(new BigDecimal("1500.00"), payment.getAmount());
        // TODO: Verify repository interactions
        verify(paymentRepository, times(1)).findById(paymentId);
        verify(paymentRepository, never()).save(any(Payment.class));
        
    
    //Ek important concept: PATCH mein null ka matlab yahan hai ki client ne amount field update nahi karni hai.

    //Is test ko complete karo. 😊
    }
    
    
    
    //Next: PATCH negative scenario
 
    @Test
    void shouldThrowExceptionWhenPATCHPaymentAmountInProcessingStatus() {

        // Arrange
        String paymentId = "PAY-104";

        Payment payment = new Payment(
                paymentId,
                new BigDecimal("1500.00"),
                PaymentStatus.PROCESSING
        );

        PaymentPatchRequest request = new PaymentPatchRequest();
        request.setAmount(new BigDecimal("2000"));

        // TODO: Mock findById()
        when(paymentRepository.findById(paymentId)).thenReturn(Optional.of(payment));


        // Act & ASSERT
        assertThrows(PaymentOperationNotAllowedException.class, ()->paymentService.patchPayment(paymentId, request));

        // TODO: Verify original payment amount remains 1500
        assertEquals(new BigDecimal("1500.00"), payment.getAmount());
        // TODO: Verify repository interactions
        verify(paymentRepository, times(1)).findById(paymentId);
        verify(paymentRepository, never()).save(any(Payment.class));
        
        }
    
    
    
    //Next: updatePaymentStatus() Unit Testing
    /**
    First scenario – Successful status transition

    Requirement:
    - Existing Payment status: INITIATED
    - Requested status: PROCESSING
    
    Expected:
    	1. Payment status PROCESSING ho.(Payment status changes to PROCESSING.)
    	2. Correct PaymentResponse return ho.(Response contains the updated status.)
    	3. History repository ka save() exactly once call ho.
    	4. History record mein old status INITIATED aur new status PROCESSING ho.
    */
    @Test
    void shouldUpdatePaymentStatusSuccessfully() {

        // Arrange
        String paymentId = "PAY-101";

        Payment payment = new Payment();
        payment.setPaymentId(paymentId);
        payment.setAmount(new BigDecimal("1500.00"));
        payment.setStatus(PaymentStatus.INITIATED);

        PaymentStatusUpdateRequest request =
                new PaymentStatusUpdateRequest(PaymentStatus.PROCESSING);

        when(paymentRepository.findById(paymentId))
                .thenReturn(Optional.of(payment));

        // Act
        PaymentResponse response =
                paymentService.updatePaymentStatus(paymentId, request);

        // Assert
        assertEquals(PaymentStatus.PROCESSING, response.getStatus());
        assertEquals(PaymentStatus.PROCESSING, payment.getStatus());

        verify(paymentRepository, times(1)).findById(paymentId);

        ArgumentCaptor<PaymentStatusHistory> captor =
                ArgumentCaptor.forClass(PaymentStatusHistory.class);

        verify(historyRepository, times(1)).save(captor.capture());

        PaymentStatusHistory savedHistory = captor.getValue();

        assertEquals(PaymentStatus.INITIATED, savedHistory.getOldStatus());
        assertEquals(PaymentStatus.PROCESSING, savedHistory.getNewStatus());
    }
    
    
    //Next test: Invalid status transition — INITIATED → SUCCESS.
    @Test
    void shouldThrowExceptionWhenInvalidPaymentStatusTransition() {

        // Arrange
        String paymentId = "PAY-102";

        Payment payment = new Payment(
                paymentId,
                new BigDecimal("1500.00"),
                PaymentStatus.INITIATED
        );

        PaymentStatusUpdateRequest request =
                new PaymentStatusUpdateRequest(PaymentStatus.SUCCESS);

        when(paymentRepository.findById(paymentId))
                .thenReturn(Optional.of(payment));

        // Act & Assert
        assertThrows(
                PaymentOperationNotAllowedException.class,
                () -> paymentService.updatePaymentStatus(paymentId, request)
        );

        // Verify payment status remains unchanged
        assertEquals(PaymentStatus.INITIATED, payment.getStatus());

        // Verify repository interactions
        verify(paymentRepository, times(1)).findById(paymentId);
        verify(historyRepository, never()).save(any(PaymentStatusHistory.class));
    
        /*Understand the important assertions
        - assertThrows() — confirms invalid transition throws the expected exception.
        - assertEquals() — confirms the payment status was not changed.
        - never() — confirms no history record was saved because validation failed before the save operation.*/
    }
    
    
    //Next: deletePayment() unit testing.
    /**
    Test 1: Successful payment deletion
    Our service method should:
    1. Fetch payment using findById().
    2. Delete the payment using delete().
    3. Not throw any exception.
    Add this test:       ****/
    @Test
    void shouldDeletePaymentSuccessfully() {

        // Arrange
        String paymentId = "PAY-103";

        Payment payment = new Payment(
                paymentId,
                new BigDecimal("1500.00"),
                PaymentStatus.INITIATED
        );

        when(paymentRepository.findById(paymentId))
                .thenReturn(Optional.of(payment));

        // Act
        paymentService.deletePayment(paymentId);

        // Assert
        verify(paymentRepository, times(1)).findById(paymentId);
        verify(paymentRepository, times(1)).delete(payment);
    

    /*
    What are we verifying?
    - findById() confirms the payment exists.
    - delete(payment) confirms the service requested deletion.
    - Since this is a Mockito unit test, it does not verify actual database deletion. That belongs to integration testing.
     */
    }
    
    
    /**Now Test 2: Delete payment that does not exist.
    Expected behaviour
    If findById() returns Optional.empty():
    - PaymentNotFoundException should be thrown.
    - delete() should never be called.
    Add this test:     ****/
    @Test
    void shouldThrowExceptionWhenDeletingNonExistingPayment() {

        // Arrange
        String paymentId = "PAY-104";

        when(paymentRepository.findById(paymentId))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(
                PaymentNotFoundException.class,
                () -> paymentService.deletePayment(paymentId)
        );

        // Verify
        verify(paymentRepository, times(1)).findById(paymentId);
        verify(paymentRepository, never()).delete(any(Payment.class));
    }


    //Concept to remember: never() is useful for negative scenarios where an operation must not execute after an exception.
}