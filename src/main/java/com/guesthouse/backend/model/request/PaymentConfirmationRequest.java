package com.guesthouse.backend.model.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentConfirmationRequest {

    @NotBlank(message = "Payment gateway ID is required")
    private String paymentGatewayId;

    @NotBlank(message = "Transaction ID is required")
    private String transactionId;

    @NotNull(message = "Payment status is required")
    private Boolean success;

    private String gatewayMessage;
}