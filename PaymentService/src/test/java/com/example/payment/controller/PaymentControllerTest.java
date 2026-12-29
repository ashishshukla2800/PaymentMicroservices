package com.example.payment.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.example.payment.dto.PaymentPatchRequest;
import com.example.payment.dto.PaymentRequest;
import com.example.payment.dto.PaymentResponse;
import com.example.payment.dto.PaymentStatusHistoryResponse;
import com.example.payment.dto.PaymentStatusUpdateRequest;
import com.example.payment.dto.PaymentUpdateRequest;
import com.example.payment.enums.PaymentStatus;
import com.example.payment.exception.PaymentNotFoundException;
import com.example.payment.exception.PaymentOperationNotAllowedException;
import com.example.payment.service.PaymentService;

import tools.jackson.databind.ObjectMapper;

/*1. First understand: Why MockMvc?
So far, we've tested our service layer directly:

PaymentResponse response = paymentService.createPayment(request);

But in a real application, the request comes through HTTP:
Postman / HTTP Client
|
POST /payments
|
PaymentController
|
Receives and validates HTTP request
|
PaymentService
|
Executes business logic
|
Repository / Database

MockMvc allows us to test the controller's HTTP behaviour without starting a real web server.

For example, we can verify:
- HTTP status: 201 Created
- Response JSON
- Request validation
- Whether the controller calls the correct service method
2. How will we test?
For our first test, we'll use:
- Real PaymentController
- Mock PaymentService
- MockMvc to simulate HTTP requests
- No actual database
 */

@WebMvcTest(PaymentController.class)
public class PaymentControllerTest {

	//Your POST endpoint returns HTTP 201 CREATED with a PaymentResponse body.
	//Let's write our first MockMvc test.

	    @Autowired
	    private MockMvc mockMvc;     // Main entry point for server-side Spring MVC test support.

	    @Autowired
	    private ObjectMapper objectMapper;

	    @MockitoBean //it registers a mock PaymentService inside Spring's context.//Annotation	    Purpose
	                                                                             //@Mock	       Creates a Mockito mock object(like paymentRepository object)
	                                                                            //@MockitoBean	 Creates a Mockito mock and registers/replaces it as a bean in Spring ApplicationContext
	    private PaymentService paymentService;
	    
	    /*
	    Understand the setup
	    Component	                Purpose
	    @WebMvcTest	                Loads the web/controller testing context
	    @Autowired MockMvc	        Simulates HTTP requests
	    @Autowired ObjectMapper	    Converts Java objects to JSON
	    @MockBean PaymentService	Provides a mock service dependency
	    
	    PaymentController is real, but PaymentService is mocked.*/
	
	    @Test
	    void shouldCreatePaymentSuccessfully() throws Exception {

	        // Arrange
	        PaymentRequest request =
	                new PaymentRequest(new BigDecimal("1500.00"));

	        PaymentResponse response =
	                new PaymentResponse(
	                        "PAY-101",
	                        new BigDecimal("1500.00"),
	                        PaymentStatus.INITIATED
	                );

	        when(paymentService.createPayment(any(PaymentRequest.class)))
	                .thenReturn(response);

	        // Act & Assert
	        mockMvc.perform(post("/payments")
	                .contentType(MediaType.APPLICATION_JSON)
	                .content(objectMapper.writeValueAsString(request)))

	                .andExpect(status().isCreated())
	                .andExpect(jsonPath("$.paymentId").value("PAY-101"))
	                .andExpect(jsonPath("$.amount").value(1500.00))
	                .andExpect(jsonPath("$.status").value("INITIATED"));

	        verify(paymentService, times(1))
	                .createPayment(any(PaymentRequest.class));
	    
	    
	        /*
	        3. Understand the execution flow
	        
	        1. mockMvc.perform(post("/payments"))
	        |  Simulates an HTTP POST request.
	        |
	        2. contentType() and content()
	        |  Sends JSON request data.
	        |
	        3. Controller receives request
	        |  Spring converts JSON into PaymentRequest and applies @Valid.
	        |
	        4. Mock PaymentService executes
	        |  Mockito returns our predefined PaymentResponse.
	        |
	        5. andExpect()  
	           Checks HTTP 201 and response JSON fields.

	        Important: This test does not create a real payment in H2. We're testing the controller's HTTP behaviour, not the service's business logic.*/
	    
	    }
	    
	    /*
	    Now let's test the negative scenario: Invalid request amount.
	    Test 2: POST with invalid amount
	    Our PaymentRequest has these validations:
	    @NotNull
	    @DecimalMin("0.01")
	    private BigDecimal amount;

	    So an amount of 0 should produce HTTP 400 Bad Request.*/
	    @Test
	    void shouldReturnBadRequestWhenAmountIsInvalid() throws Exception {

	        // Arrange
	        PaymentRequest request =
	                new PaymentRequest(new BigDecimal("0"));

	        // Act & Assert
	        mockMvc.perform(post("/payments")
	                .contentType(MediaType.APPLICATION_JSON)
	                .content(objectMapper.writeValueAsString(request)))

	                .andExpect(status().isBadRequest());

	        // Verify service should never be called
	        verify(paymentService, never())
	                .createPayment(any(PaymentRequest.class));
	    }
	    
	    
	    /*
	    
	    Next: GET /payments/{paymentId}
	    We'll test two scenarios:
	    1. Payment exists → HTTP 200 OK with PaymentResponse.
	    2. Payment doesn't exist → HTTP 404 Not Found.
	    
	    */
	    
	    //Test 3: GET payment successfully

	    @Test
	    void shouldReturnPaymentWhenPaymentExists() throws Exception {

	        // Arrange
	        String paymentId = "PAY-101";

	        PaymentResponse response = new PaymentResponse(
	                paymentId,
	                new BigDecimal("1500.00"),
	                PaymentStatus.INITIATED
	        );

	        when(paymentService.getPaymentById(paymentId))
	                .thenReturn(response);

	        // Act & Assert
	        mockMvc.perform(get("/payments/{paymentId}", paymentId))

	                .andExpect(status().isOk())
	                .andExpect(jsonPath("$.paymentId").value(paymentId))
	                .andExpect(jsonPath("$.amount").value(1500.00))
	                .andExpect(jsonPath("$.status").value("INITIATED"));

	        verify(paymentService, times(1)).getPaymentById(paymentId);
	    }


	    /**
	    Understand the flow
	    1. Mockito prepares a predefined PaymentResponse.
	    2. MockMvc sends GET request to /payments/PAY-101.
	    3. Controller calls paymentService.getPaymentById().
	    4. Mock service returns our predefined response.
	    5. MockMvc verifies HTTP 200 and JSON fields.*/
	    
	    //Test 4: GET payment not found
	    
	    @Test
	    void shouldReturnNotFoundWhenPaymentDoesNotExist() throws Exception {

	        // Arrange
	        String paymentId = "PAY-999";

	        when(paymentService.getPaymentById(paymentId))
	                .thenThrow(new PaymentNotFoundException(
	                        "Payment not found with id: " + paymentId
	                ));

	        // Act & Assert
	        mockMvc.perform(get("/payments/{paymentId}", paymentId))

	                .andExpect(status().isNotFound());

	        verify(paymentService, times(1)).getPaymentById(paymentId);
	 

	    // Important: In this test, we're checking your global exception handler (@RestControllerAdvice) integration with the controller.
        }


	    /**Next.. Your PUT endpoint returns HTTP 200 OK when the update succeeds.
	    Let's cover all three scenarios.*/
	    
	    //Test 5: Successful PUT update
	    
	    @Test
	    void shouldUpdatePaymentSuccessfully() throws Exception {

	        // Arrange
	        String paymentId = "PAY-101";

	        PaymentUpdateRequest request =
	                new PaymentUpdateRequest(new BigDecimal("2000.00"));

	        PaymentResponse response = new PaymentResponse(
	                paymentId,
	                new BigDecimal("2000.00"),
	                PaymentStatus.INITIATED
	        );

	        when(paymentService.updatePayment(
	                eq(paymentId), any(PaymentUpdateRequest.class)))
	                .thenReturn(response);

	        // Act & Assert
	        mockMvc.perform(put("/payments/{paymentId}", paymentId)
	                .contentType(MediaType.APPLICATION_JSON)
	                .content(objectMapper.writeValueAsString(request)))

	                .andExpect(status().isOk())
	                .andExpect(jsonPath("$.paymentId").value(paymentId))
	                .andExpect(jsonPath("$.amount").value(2000.00))
	                .andExpect(jsonPath("$.status").value("INITIATED"));

	        verify(paymentService, times(1))
	                .updatePayment(eq(paymentId), any(PaymentUpdateRequest.class));
	    }


	    /*
	    Understand eq() here
	    eq(paymentId)
	    It tells Mockito to match this exact payment ID.

	    We use it alongside any() because Mockito requires consistent argument matchers when matching multiple arguments.*/
	    
	    //Test 6: Payment not found
	    
	    @Test
	    void shouldReturnNotFoundWhenUpdatingNonExistingPayment() throws Exception {

	        // Arrange
	        String paymentId = "PAY-999";

	        PaymentUpdateRequest request =
	                new PaymentUpdateRequest(new BigDecimal("2000.00"));

	        when(paymentService.updatePayment(
	                eq(paymentId), any(PaymentUpdateRequest.class)))
	                .thenThrow(new PaymentNotFoundException(
	                        "Payment not found with id: " + paymentId
	                ));

	        // Act & Assert
	        mockMvc.perform(put("/payments/{paymentId}", paymentId)
	                .contentType(MediaType.APPLICATION_JSON)
	                .content(objectMapper.writeValueAsString(request)))

	                .andExpect(status().isNotFound());

	        verify(paymentService, times(1))
	                .updatePayment(eq(paymentId), any(PaymentUpdateRequest.class));
	    }


	    //Test 7: Update not allowed
	    //Suppose payment is already in PROCESSING status. Our business rule does not allow amount updates after INITIATED.
	    
	    @Test
	    void shouldReturnConflictWhenPaymentUpdateIsNotAllowed() throws Exception {

	        // Arrange
	        String paymentId = "PAY-101";

	        PaymentUpdateRequest request =
	                new PaymentUpdateRequest(new BigDecimal("2000.00"));

	        when(paymentService.updatePayment(
	                eq(paymentId), any(PaymentUpdateRequest.class)))
	                .thenThrow(new PaymentOperationNotAllowedException(
	                        "Payment amount cannot be updated in current status"
	                ));

	        // Act & Assert
	        mockMvc.perform(put("/payments/{paymentId}", paymentId)
	                .contentType(MediaType.APPLICATION_JSON)
	                .content(objectMapper.writeValueAsString(request)))

	                .andExpect(status().isConflict());

	        verify(paymentService, times(1))
	                .updatePayment(eq(paymentId), any(PaymentUpdateRequest.class));
	    

	    //Important learning: These are controller tests. We mock the service, so we're not re-testing the business rule itself. We're verifying that the controller and global exception handler produce the correct HTTP responses when the service returns or throws these outcomes.
        }

	    /**
	    
	    Next: PATCH /payments/{paymentId}
	    We'll cover:
	    1. Successful partial update → 200 OK.
	    2. Payment not found → 404.
	    3. Update not allowed → 409.
	    4. Invalid amount → 400.
	    
	    */
	    
	    ///Next: Your PATCH endpoint is similar to PUT, but it accepts PaymentPatchRequest, where amount is optional.

	    //Let's write four tests.
	    
	    //Test 8: Successful PATCH update
	    @Test
	    void shouldPatchPaymentSuccessfully() throws Exception {

	        // Arrange
	        String paymentId = "PAY-101";

	        PaymentPatchRequest request =
	                new PaymentPatchRequest(new BigDecimal("2500.00"));

	        PaymentResponse response = new PaymentResponse(
	                paymentId,
	                new BigDecimal("2500.00"),
	                PaymentStatus.INITIATED
	        );

	        when(paymentService.patchPayment(
	                eq(paymentId), any(PaymentPatchRequest.class)))
	                .thenReturn(response);

	        // Act & Assert
	        mockMvc.perform(patch("/payments/{paymentId}", paymentId)
	                .contentType(MediaType.APPLICATION_JSON)
	                .content(objectMapper.writeValueAsString(request)))

	                .andExpect(status().isOk())
	                .andExpect(jsonPath("$.paymentId").value(paymentId))
	                .andExpect(jsonPath("$.amount").value(2500.00))
	                .andExpect(jsonPath("$.status").value("INITIATED"));

	        verify(paymentService, times(1))
	                .patchPayment(eq(paymentId), any(PaymentPatchRequest.class));
	    }


	    //Test 9: Payment not found
	    @Test
	    void shouldReturnNotFoundWhenPatchingNonExistingPayment() throws Exception {

	        // Arrange
	        String paymentId = "PAY-999";

	        PaymentPatchRequest request =
	                new PaymentPatchRequest(new BigDecimal("2500.00"));

	        when(paymentService.patchPayment(
	                eq(paymentId), any(PaymentPatchRequest.class)))
	                .thenThrow(new PaymentNotFoundException(
	                        "Payment not found with id: " + paymentId
	                ));

	        // Act & Assert
	        mockMvc.perform(patch("/payments/{paymentId}", paymentId)
	                .contentType(MediaType.APPLICATION_JSON)
	                .content(objectMapper.writeValueAsString(request)))

	                .andExpect(status().isNotFound());

	        verify(paymentService, times(1))
	                .patchPayment(eq(paymentId), any(PaymentPatchRequest.class));
	    }


	    //Test 10: Update not allowed
	    @Test
	    void shouldReturnConflictWhenPatchIsNotAllowed() throws Exception {

	        // Arrange
	        String paymentId = "PAY-101";

	        PaymentPatchRequest request =
	                new PaymentPatchRequest(new BigDecimal("2500.00"));

	        when(paymentService.patchPayment(
	                eq(paymentId), any(PaymentPatchRequest.class)))
	                .thenThrow(new PaymentOperationNotAllowedException(
	                        "Payment amount cannot be updated in current status"
	                ));

	        // Act & Assert
	        mockMvc.perform(patch("/payments/{paymentId}", paymentId)
	                .contentType(MediaType.APPLICATION_JSON)
	                .content(objectMapper.writeValueAsString(request)))

	                .andExpect(status().isConflict());

	        verify(paymentService, times(1))
	                .patchPayment(eq(paymentId), any(PaymentPatchRequest.class));
	    }


	    //Test 11: Invalid amount
	    //Amount -100 violates @DecimalMin("0.01").
	    @Test
	    void shouldReturnBadRequestWhenPatchAmountIsInvalid() throws Exception {

	        // Arrange
	        PaymentPatchRequest request =
	                new PaymentPatchRequest(new BigDecimal("-100"));

	        // Act & Assert
	        mockMvc.perform(patch("/payments/{paymentId}", "PAY-101")
	                .contentType(MediaType.APPLICATION_JSON)
	                .content(objectMapper.writeValueAsString(request)))

	                .andExpect(status().isBadRequest());

	        verify(paymentService, never())
	                .patchPayment(anyString(), any(PaymentPatchRequest.class));
	    
	    
	    /*
	    Important concept
	    Notice the difference between Test 10 and Test 11:
	    - Test 10: Request is valid, reaches service, but business rule rejects it → 409 Conflict.
	    - Test 11: Request fails DTO validation before service execution → 400 Bad Request.
	    */
	    }
	    
	    /**
	    Next: PATCH payment status
	    Our endpoint:
	    @PatchMapping("/{paymentId}/status")


	    We'll test:
	    1. Successful status update → 200 OK.
	    2. Payment not found → 404.
	    3. Invalid status transition → 409.
	    4. Missing status in request → 400.
	    */
	    
	    ////Your status update endpoint(PATCH) returns HTTP 200 OK on successful status transition.

	    //Let's implement all four scenarios.
	    
	    //Test 12: Successful status update
	    //Scenario: INITIATED → PROCESSING
	    @Test
	    void shouldUpdatePaymentStatusSuccessfully() throws Exception {

	        // Arrange
	        String paymentId = "PAY-101";

	        PaymentStatusUpdateRequest request =
	                new PaymentStatusUpdateRequest(PaymentStatus.PROCESSING);

	        PaymentResponse response = new PaymentResponse(
	                paymentId,
	                new BigDecimal("1500.00"),
	                PaymentStatus.PROCESSING
	        );

	        when(paymentService.updatePaymentStatus(
	                eq(paymentId), any(PaymentStatusUpdateRequest.class)))
	                .thenReturn(response);

	        // Act & Assert
	        mockMvc.perform(patch("/payments/{paymentId}/status", paymentId)
	                .contentType(MediaType.APPLICATION_JSON)
	                .content(objectMapper.writeValueAsString(request)))

	                .andExpect(status().isOk())
	                .andExpect(jsonPath("$.paymentId").value(paymentId))
	                .andExpect(jsonPath("$.amount").value(1500.00))
	                .andExpect(jsonPath("$.status").value("PROCESSING"));

	        verify(paymentService, times(1))
	                .updatePaymentStatus(eq(paymentId),
	                        any(PaymentStatusUpdateRequest.class));
	    }


	    //Test 13: Payment not found
	    @Test
	    void shouldReturnNotFoundWhenPaymentStatusUpdateForMissingPayment()
	            throws Exception {

	        // Arrange
	        String paymentId = "PAY-999";

	        PaymentStatusUpdateRequest request =
	                new PaymentStatusUpdateRequest(PaymentStatus.PROCESSING);

	        when(paymentService.updatePaymentStatus(
	                eq(paymentId), any(PaymentStatusUpdateRequest.class)))
	                .thenThrow(new PaymentNotFoundException(
	                        "Payment not found with id: " + paymentId
	                ));

	        // Act & Assert
	        mockMvc.perform(patch("/payments/{paymentId}/status", paymentId)
	                .contentType(MediaType.APPLICATION_JSON)
	                .content(objectMapper.writeValueAsString(request)))

	                .andExpect(status().isNotFound());

	        verify(paymentService, times(1))
	                .updatePaymentStatus(eq(paymentId),
	                        any(PaymentStatusUpdateRequest.class));
	    }


	    //Test 14: Invalid status transition
	    //Scenario: INITIATED → SUCCESS is not allowed.
	    @Test
	    void shouldReturnConflictWhenStatusTransitionIsInvalid()
	            throws Exception {

	        // Arrange
	        String paymentId = "PAY-101";

	        PaymentStatusUpdateRequest request =
	                new PaymentStatusUpdateRequest(PaymentStatus.SUCCESS);

	        when(paymentService.updatePaymentStatus(
	                eq(paymentId), any(PaymentStatusUpdateRequest.class)))
	                .thenThrow(new PaymentOperationNotAllowedException(
	                        "Invalid payment status transition"
	                ));

	        // Act & Assert
	        mockMvc.perform(patch("/payments/{paymentId}/status", paymentId)
	                .contentType(MediaType.APPLICATION_JSON)
	                .content(objectMapper.writeValueAsString(request)))

	                .andExpect(status().isConflict());

	        verify(paymentService, times(1))
	                .updatePaymentStatus(eq(paymentId),
	                        any(PaymentStatusUpdateRequest.class));
	    }


	    //Test 15: Missing status in request
	    //Here we'll send an empty JSON object {}.
	    @Test
	    void shouldReturnBadRequestWhenStatusIsMissing() throws Exception {

	        // Act & Assert
	        mockMvc.perform(patch("/payments/{paymentId}/status", "PAY-101")
	                .contentType(MediaType.APPLICATION_JSON)
	                .content("{}"))

	                .andExpect(status().isBadRequest());

	        verify(paymentService, never())
	                .updatePaymentStatus(
	                        anyString(),
	                        any(PaymentStatusUpdateRequest.class));
	    

	    /*
	    This assumes your PaymentStatusUpdateRequest.status field has @NotNull, as in our existing validation design.
	    Important distinction
	    Scenario	        HTTP response	Service called?
	    Successful update	200	            Yes
	    Payment missing	    404	            Yes
	    Invalid transition	409	            Yes
	    Missing status	    400	            No
	    Your task: Run all four tests and share the result.

	    After this, we'll test DELETE and payment history endpoints, then review the complete MockMvc test suite.
	    */
        }
	    
	    /**
	    Next: DELETE /payments/{paymentId}
	    We'll test:
	    1. Successful deletion → HTTP 204 No Content.
	    2. Payment not found → HTTP 404 Not Found.
	    */
	    
	    //Perfect. Your DELETE endpoint returns 204 No Content on successful deletion.

	    //Let's write two tests.
	    //Test 16: Successful payment deletion
	    @Test
	    void shouldDeletePaymentSuccessfully() throws Exception {

	        // Arrange
	        String paymentId = "PAY-101";

	        // Act & Assert
	        mockMvc.perform(delete("/payments/{paymentId}", paymentId))

	                .andExpect(status().isNoContent())
	                .andExpect(content().string(""));

	        verify(paymentService, times(1)).deletePayment(paymentId);
	    
	    /**
	    Why no when().thenReturn()?
	    Because your service method deletePayment() returns void.

	    We don't need to configure a return value. By default, Mockito does nothing for void methods unless configured otherwise.*/
        }
	    
	    //Test 17: Payment not found
	    @Test
	    void shouldReturnNotFoundWhenDeletingNonExistingPayment()
	            throws Exception {

	        // Arrange
	        String paymentId = "PAY-999";

	        doThrow(new PaymentNotFoundException(
	                "Payment not found with id: " + paymentId
	        )).when(paymentService).deletePayment(paymentId);

	        // Act & Assert
	        mockMvc.perform(delete("/payments/{paymentId}", paymentId))

	                .andExpect(status().isNotFound());

	        verify(paymentService, times(1)).deletePayment(paymentId);
	    


	    /**
	    Important concept: For void methods, Mockito uses doThrow().when() to configure an exception.
	    Expected results:
	    Scenario	        HTTP status
	    Successful deletion	204
	    Payment not found	404
	    */
	    }
	    
	    
	    
	    /*Perfect. Your history endpoint returns ResponseEntity<List<PaymentStatusHistoryResponse>> with HTTP 200 OK.

	    We'll test three scenarios:
	    1. History exists → 200 with history JSON.
	    2. Payment exists but history is empty → 200 with empty array [].
	    3. Payment doesn't exist → 404
	    */
	    
	    //Test 18: History records found
	    
	    @Test
	    void shouldReturnPaymentStatusHistorySuccessfully() throws Exception {

	        // Arrange
	        String paymentId = "PAY-101";

	        List<PaymentStatusHistoryResponse> history = List.of(
	                new PaymentStatusHistoryResponse(
	                        PaymentStatus.INITIATED,
	                        PaymentStatus.PROCESSING,
	                        LocalDateTime.of(2026, 12, 29, 10, 0)
	                ),
	                new PaymentStatusHistoryResponse(
	                        PaymentStatus.PROCESSING,
	                        PaymentStatus.SUCCESS,
	                        LocalDateTime.of(2026, 12, 29, 10, 5)
	                )
	        );

	        when(paymentService.getPaymentStatusHistory(paymentId))
	                .thenReturn(history);

	        // Act & Assert
	        mockMvc.perform(get("/payments/{paymentId}/history", paymentId))

	                .andExpect(status().isOk())
	                .andExpect(jsonPath("$.length()").value(2))
	                .andExpect(jsonPath("$[0].oldStatus").value("INITIATED"))
	                .andExpect(jsonPath("$[0].newStatus").value("PROCESSING"))
	                .andExpect(jsonPath("$[1].oldStatus").value("PROCESSING"))
	                .andExpect(jsonPath("$[1].newStatus").value("SUCCESS"));

	        verify(paymentService, times(1))
	                .getPaymentStatusHistory(paymentId);
	    }


	   // Test 19: Empty history
	   // If a payment exists but has no status changes, the service returns an empty list.
	    @Test
	    void shouldReturnEmptyHistoryWhenNoHistoryExists() throws Exception {

	        // Arrange
	        String paymentId = "PAY-101";

	        when(paymentService.getPaymentStatusHistory(paymentId))
	                .thenReturn(Collections.emptyList());

	        // Act & Assert
	        mockMvc.perform(get("/payments/{paymentId}/history", paymentId))

	                .andExpect(status().isOk())
	                .andExpect(content().json("[]"));

	        verify(paymentService, times(1))
	                .getPaymentStatusHistory(paymentId);
	    }


	   //Test 20: Payment not found
	    @Test
	    void shouldReturnNotFoundWhenPaymentHistoryIsRequestedForMissingPayment()
	            throws Exception {

	        // Arrange
	        String paymentId = "PAY-999";

	        when(paymentService.getPaymentStatusHistory(paymentId))
	                .thenThrow(new PaymentNotFoundException(
	                        "Payment not found with id: " + paymentId
	                ));

	        // Act & Assert
	        mockMvc.perform(get("/payments/{paymentId}/history", paymentId))

	                .andExpect(status().isNotFound());

	        verify(paymentService, times(1))
	                .getPaymentStatusHistory(paymentId);
	    }


	    /**
	    Important concept: JSON array indexing
	    In the first test:
	    - $ means the root JSON response.
	    - $[0] means the first array element.
	    - $[1] means the second array element.
	    - $.length() checks the array size.
	    We're verifying that the controller returns the history in the expected structure.*/
}
