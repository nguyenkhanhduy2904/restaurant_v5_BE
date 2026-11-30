package com.nkduy.restaurant_application.order2.dto;

public record PreviewErrorDto(
        String lineId,
        String message,
        PreviewErrorCode code
) {
}
