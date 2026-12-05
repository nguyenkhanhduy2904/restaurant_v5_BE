package com.nkduy.restaurant_application.complaint.dto.response;

import java.math.BigDecimal;

public record CreateComplaintResultResponse(
        String id,
        String complaintId,
        String orderId,
        String userId,
        String userName,
        String note,
        String solution,
        BigDecimal amount

) {
}
