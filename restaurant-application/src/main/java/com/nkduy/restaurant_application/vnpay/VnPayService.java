package com.nkduy.restaurant_application.vnpay;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.TreeMap;

@Service
@RequiredArgsConstructor
public class VnPayService {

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
            BigDecimal amount,
            String clientIp
    ) {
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
}