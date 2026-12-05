package com.nkduy.restaurant_application.complaint.dto.request;

import java.util.List;

public record CreateComplaintRequest(
        String orderId,
        String description,
        List<String> orderItemIds,
        List<String> evidents
) {
}
