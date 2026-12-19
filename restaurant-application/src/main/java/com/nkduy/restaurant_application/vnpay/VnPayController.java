package com.nkduy.restaurant_application.vnpay;

import com.nkduy.restaurant_application.vnpay.dto.VnPayTestRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;
@Slf4j
@RestController
@RequestMapping("/api/v1/vnpay")
@RequiredArgsConstructor
public class VnPayController {

    private final VnPayService vnPayService;

    @PostMapping("/test-payment")
    public ResponseEntity<?> createTestPayment(
            @Valid @RequestBody VnPayTestRequest request

    ) {
        String transactionRef = UUID.randomUUID()
                .toString()
                .replace("-", "");



        String paymentUrl = vnPayService.createPaymentUrl(
                transactionRef,
                request.amount()

        );

        return ResponseEntity.ok(Map.of(
                "transactionRef", transactionRef,
                "amount", request.amount(),
                "paymentUrl", paymentUrl
        ));
    }

    @GetMapping("/ipn")
    public Map<String, String> ipn(@RequestParam Map<String, String> params) {
        try {
            return vnPayService.processIpn(params);
        } catch (Exception e) {
            log.error("VNPAY IPN failed", e);
            return Map.of("RspCode", "99", "Message", "Unknown error");
        }
    }

}