package com.nkduy.restaurant_application.vnpay;

import com.nkduy.restaurant_application.vnpay.dto.VnPayTestRequest;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/vnpay")
@RequiredArgsConstructor
public class VnPayTestController {

    private final VnPayService vnPayService;

    @PostMapping("/test-payment")
    public ResponseEntity<?> createTestPayment(
            @Valid @RequestBody VnPayTestRequest request,
            HttpServletRequest httpRequest
    ) {
        String transactionRef = UUID.randomUUID()
                .toString()
                .replace("-", "");

        String clientIp = httpRequest.getRemoteAddr();

        String paymentUrl = vnPayService.createPaymentUrl(
                transactionRef,
                request.amount(),
                clientIp
        );

        return ResponseEntity.ok(Map.of(
                "transactionRef", transactionRef,
                "amount", request.amount(),
                "paymentUrl", paymentUrl
        ));
    }
}