package com.nkduy.restaurant_application.complaint.dto.response;

public record CreateComplaintResponse(
        String complaintId,
        String orderId,
        String status
) {
}
