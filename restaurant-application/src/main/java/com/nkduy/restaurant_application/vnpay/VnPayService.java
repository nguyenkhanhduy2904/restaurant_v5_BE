package com.nkduy.restaurant_application.vnpay;

import com.nkduy.restaurant_application.order.repository.PaymentRepository;
import com.nkduy.restaurant_application.order2.dto.PaymentStatus;
import com.nkduy.restaurant_application.order2.entity.Payment;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.TreeMap;
@Slf4j
@Service
@RequiredArgsConstructor
public class VnPayService {


    private final PaymentRepository paymentRepository;

    private static final String VERSION = "2.1.0";
    private static final String COMMAND = "pay";
    private static final String CURRENCY = "VND";
    private static final String LOCALE = "vn";
    private static final String ORDER_TYPE = "other";

    private static final ZoneId VN_ZONE =
            ZoneId.of("Asia/Ho_Chi_Minh");

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    private final VnPayProperties properties;
    private final VnPaySignatureService signatureService;

    public String createPaymentUrl(
            String transactionRef,
            BigDecimal amount

    ) {
        String clientIp = getClientIp();
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("Invalid payment amount");
        }

        long vnpAmount = amount.movePointRight(2).longValueExact();

        LocalDateTime now = LocalDateTime.now(VN_ZONE);

        Map<String, String> params = new TreeMap<>();

        params.put("vnp_Version", VERSION);
        params.put("vnp_Command", COMMAND);
        params.put("vnp_TmnCode", properties.tmnCode());
        params.put("vnp_Amount", String.valueOf(vnpAmount));
        params.put("vnp_CurrCode", CURRENCY);
        params.put("vnp_TxnRef", transactionRef);
        params.put("vnp_OrderInfo", "Payment for order " + transactionRef);
        params.put("vnp_OrderType", ORDER_TYPE);
        params.put("vnp_Locale", LOCALE);
        params.put("vnp_ReturnUrl", properties.returnUrl());
        params.put("vnp_IpAddr", clientIp);
        params.put("vnp_CreateDate", now.format(DATE_FORMAT));
        params.put("vnp_ExpireDate",
                now.plusMinutes(15).format(DATE_FORMAT));

        // Generate signature from sorted parameters.
//        String hashData = VnPayParameterUtils.buildHashData(params);
//
//        String secureHash = signatureService.sign(hashData);
//
//        // Add signature after signing.
//        params.put("vnp_SecureHash", secureHash);
//
//        String queryString =
//                VnPayParameterUtils.buildQueryString(params);
//
//        return properties.paymentUrl() + "?" + queryString;

        String hashData = VnPayParameterUtils.buildHashData(params);
        String secureHash = signatureService.sign(hashData);

        return properties.paymentUrl() + "?" + hashData + "&vnp_SecureHash=" + secureHash;
    }


    private String getClientIp() {
        ServletRequestAttributes attributes =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();

        if (attributes == null) {
            throw new IllegalStateException("No active HTTP request");
        }

        return attributes.getRequest().getRemoteAddr();
    }

    @Transactional
    public Map<String, String> processIpn(Map<String, String> params) {

        String receivedSignature = params.get("vnp_SecureHash");

        if (receivedSignature == null ||
                !signatureService.verify(
                        VnPayParameterUtils.buildHashData(params),
                        receivedSignature
                )) {
            return Map.of("RspCode", "97", "Message", "Invalid signature");
        }

        // 2. Verify merchant
        if (!properties.tmnCode().equals(params.get("vnp_TmnCode"))) {
            return Map.of("RspCode", "97", "Message", "Invalid merchant");
        }

        // 3. Find payment using our Payment UUID
        String paymentId = params.get("vnp_TxnRef");

        if (paymentId == null || paymentId.isBlank()) {
            return Map.of("RspCode", "01", "Message", "Order not found");
        }

        Payment payment = paymentRepository.findById(paymentId).orElse(null);

        if (payment == null) {
            return Map.of("RspCode", "01", "Message", "Order not found");
        }

        try {
            long receivedAmount = Long.parseLong(params.get("vnp_Amount"));
            long expectedAmount = payment.getAmount()
                    .multiply(BigDecimal.valueOf(100))
                    .longValueExact();

            if (receivedAmount != expectedAmount) {
                return Map.of("RspCode", "04", "Message", "Invalid amount");
            }
        } catch (Exception e) {
            return Map.of("RspCode", "04", "Message", "Invalid amount");
        }

        //  Prevent processing the same notification twice
        if (payment.getPaymentStatus() != PaymentStatus.PENDING) {
            return Map.of("RspCode", "02", "Message", "Order already confirmed");
        }

        // Determine payment result
        boolean success =
                "00".equals(params.get("vnp_ResponseCode")) &&
                        "00".equals(params.get("vnp_TransactionStatus"));

        if (success) {
            payment.setPaymentStatus(PaymentStatus.COMPLETED);

        } else {
            payment.setPaymentStatus(PaymentStatus.FAILED);
        }
        payment.setUpdatedAt(Instant.now());

        payment.setTransactionRef(params.get("vnp_TransactionNo"));

        paymentRepository.save(payment);

        return Map.of("RspCode", "00", "Message", "Confirm Success");

    }
}