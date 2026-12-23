package com.nkduy.restaurant_application.vnpay;

import com.nkduy.restaurant_application.order.repository.PaymentRepository;
import com.nkduy.restaurant_application.order2.dto.PaymentMethod;
import com.nkduy.restaurant_application.order2.dto.PaymentStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;

@Slf4j
@Component
@RequiredArgsConstructor
public class VnPayExpiryJob {

    // the payment link lasts 15 minutes; the extra 5 let a last-minute result arrive
    static final Duration TIMEOUT = Duration.ofMinutes(20);

    private final PaymentRepository paymentRepository;
    private final VnPayService vnPayService;

    @Scheduled(fixedDelay = 60_000)
    public void expireUnpaid() {
        for (String id : paymentRepository.findIds(
                PaymentMethod.VN_PAY, PaymentStatus.PENDING, Instant.now().minus(TIMEOUT))) {
            try {
                vnPayService.expirePayment(id); // one transaction each
            } catch (Exception e) {
                log.error("Could not expire payment {}", id, e);
            }
        }
    }
}
