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

    @GetMapping(value = "/return", produces = "text/html;charset=UTF-8")
    public String paymentReturn(@RequestParam Map<String, String> params) {
        // Same checks as the IPN; ipn() also catches and logs errors.
        String code = ipn(params).get("RspCode");

        boolean accepted = "00".equals(code) || "02".equals(code);
        boolean paid = accepted
                && "00".equals(params.get("vnp_ResponseCode"))
                && "00".equals(params.get("vnp_TransactionStatus"));

        return "<html><meta name='viewport' content='width=device-width,initial-scale=1'>"
                + "<body style='text-align:center;font-family:sans-serif;padding-top:80px'>"
                + "<h2>" + (paid ? "Payment successful" : "Payment not completed") + "</h2>"
                + "<p>Close this page to return to the app.</p></body></html>";
    }

}