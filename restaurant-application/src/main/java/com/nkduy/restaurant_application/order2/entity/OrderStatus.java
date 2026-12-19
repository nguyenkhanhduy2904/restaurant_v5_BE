package com.nkduy.restaurant_application.order2.entity;

public enum OrderStatus {
    PENDING,
    REJECTED,
    CANCELLED,
    PREPARING,
    DELIVERING,
    COMPLETED,
    DELIVERY_FAILED;

    public boolean canMoveTo(OrderStatus nextStatus) {
        return switch (this){
            case PENDING -> nextStatus == PREPARING || nextStatus == REJECTED;
            case REJECTED, CANCELLED, COMPLETED, DELIVERY_FAILED -> false;
            case PREPARING -> nextStatus == DELIVERING;
            case DELIVERING -> nextStatus == COMPLETED || nextStatus == DELIVERY_FAILED;

        };
    }
}
