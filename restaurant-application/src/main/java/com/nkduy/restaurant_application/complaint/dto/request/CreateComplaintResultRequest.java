package com.nkduy.restaurant_application.complaint.dto.request;

import java.math.BigDecimal;

public record CreateComplaintResultRequest(
        String note,
        String solution,
        BigDecimal amount
) {
}
