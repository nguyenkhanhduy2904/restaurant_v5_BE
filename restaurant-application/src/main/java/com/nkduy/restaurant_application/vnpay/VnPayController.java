package com.nkduy.restaurant_application.vnpay;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
@Slf4j
@RestController
@RequestMapping("/api/v1/vnpay")
@RequiredArgsConstructor
public class VnPayController {

    private final VnPayService vnPayService;

    @GetMapping("/ipn")
    public Map<String, String> ipn(@RequestParam Map<String, String> params) {
        try {
            Map<String, String> result = vnPayService.processIpn(params);
            log.info("VNPAY IPN txnRef={} tmnCode={} responseCode={} status={} -> RspCode={} ({})",
                    params.get("vnp_TxnRef"), params.get("vnp_TmnCode"),
                    params.get("vnp_ResponseCode"), params.get("vnp_TransactionStatus"),
                    result.get("RspCode"), result.get("Message"));
            return result;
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