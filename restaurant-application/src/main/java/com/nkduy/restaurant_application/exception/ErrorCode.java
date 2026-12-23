package com.nkduy.restaurant_application.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

/**
 * Error codes sent to the app. The app translates the code; the English text here is only for logs.
 * A {name} in the text is replaced by the param with that name.
 * The app matches on the constant name, so renaming one breaks its translation.
 */
@Getter
@RequiredArgsConstructor
public enum ErrorCode {
    // General
    VALIDATION_FAILED(HttpStatus.BAD_REQUEST, "Validation failed"),
    MALFORMED_REQUEST(HttpStatus.BAD_REQUEST, "Malformed request body"),
    SIGN_IN_REQUIRED(HttpStatus.UNAUTHORIZED, "Sign in required"),
    ACCESS_DENIED(HttpStatus.FORBIDDEN, "Access denied"),
    ENDPOINT_NOT_FOUND(HttpStatus.NOT_FOUND, "Endpoint not found"),
    METHOD_NOT_ALLOWED(HttpStatus.METHOD_NOT_ALLOWED, "Method not allowed"),
    INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "Something went wrong"),

    // Input values
    FIELD_REQUIRED(HttpStatus.BAD_REQUEST, "{field} is required"),
    FIELD_TOO_LONG(HttpStatus.BAD_REQUEST, "{field} must be at most {max} characters"),
    VALUE_MUST_BE_POSITIVE(HttpStatus.BAD_REQUEST, "{field} must be greater than 0"),
    INVALID_DATE_RANGE(HttpStatus.BAD_REQUEST, "Start date must be before end date"),
    DATE_IN_PAST(HttpStatus.BAD_REQUEST, "{field} must be in the future"),

    // Account and sign in
    INVALID_CREDENTIALS(HttpStatus.UNAUTHORIZED, "Invalid email or password"),
    ACCOUNT_DISABLED(HttpStatus.UNAUTHORIZED, "Account is disabled"),
    INVALID_REFRESH_TOKEN(HttpStatus.UNAUTHORIZED, "Invalid refresh token"),
    REFRESH_TOKEN_EXPIRED(HttpStatus.UNAUTHORIZED, "Refresh token has expired"),
    EMAIL_ALREADY_EXISTS(HttpStatus.CONFLICT, "Email already exists"),
    EMAIL_NOT_FOUND(HttpStatus.NOT_FOUND, "Email not found"),
    EMAIL_NOT_VERIFIED(HttpStatus.BAD_REQUEST, "Email not verified"),
    LOCAL_CREDENTIAL_NOT_FOUND(HttpStatus.NOT_FOUND, "Local credential not found"),
    INCORRECT_OLD_PASSWORD(HttpStatus.BAD_REQUEST, "Incorrect old password"),
    OTP_INVALID(HttpStatus.BAD_REQUEST, "Invalid OTP"),
    OTP_EXPIRED(HttpStatus.BAD_REQUEST, "OTP expired"),

    // Things not found
    USER_NOT_FOUND(HttpStatus.NOT_FOUND, "User not found"),
    STAFF_NOT_FOUND(HttpStatus.NOT_FOUND, "Staff not found"),
    ADDRESS_NOT_FOUND(HttpStatus.NOT_FOUND, "Address not found"),
    BRANCH_NOT_FOUND(HttpStatus.NOT_FOUND, "Branch not found"),
    INGREDIENT_NOT_FOUND(HttpStatus.NOT_FOUND, "Ingredient not found"),
    PRODUCT_NOT_FOUND(HttpStatus.NOT_FOUND, "Product not found"),
    TAG_NOT_FOUND(HttpStatus.NOT_FOUND, "Tag not found"),
    ORDER_NOT_FOUND(HttpStatus.NOT_FOUND, "Order not found"),
    ORDER_ITEM_NOT_FOUND(HttpStatus.NOT_FOUND, "One or more order items not found"),
    COMPLAINT_NOT_FOUND(HttpStatus.NOT_FOUND, "Complaint not found"),
    UPLOAD_NOT_FOUND(HttpStatus.NOT_FOUND, "Upload not found"),
    VOUCHER_NOT_FOUND(HttpStatus.NOT_FOUND, "Voucher not found"),

    // Ingredients, products, orders, reviews
    INGREDIENT_ALREADY_EXISTS(HttpStatus.CONFLICT, "Ingredient already exists"),
    INSUFFICIENT_STOCK(HttpStatus.CONFLICT, "Not enough ingredient in stock"),
    TAG_ALREADY_EXISTS(HttpStatus.CONFLICT, "Tag already exists"),
    EXCLUDED_BRANCHES_REQUIRED(HttpStatus.BAD_REQUEST,
            "An excluded list is required when not every item is available"),
    DATE_RANGE_REQUIRED(HttpStatus.BAD_REQUEST, "from and to must be provided"),
    ORDER_NOT_READY(HttpStatus.BAD_REQUEST, "Order is not ready to be placed"),
    ORDER_CANNOT_BE_CANCELLED(HttpStatus.CONFLICT, "Order cannot be cancelled in its current status"),
    ORDER_STATUS_CHANGE_NOT_ALLOWED(HttpStatus.CONFLICT, "Order cannot be moved to this status"),
    ORDER_NOT_PAID(HttpStatus.CONFLICT, "Order has not been paid yet"),
    COMPLAINT_WINDOW_CLOSED(HttpStatus.CONFLICT,
            "A complaint can only be created within 24 hours of the order"),
    REVIEW_EMPTY(HttpStatus.BAD_REQUEST, "No review to post"),
    REVIEW_DUPLICATE_ITEM(HttpStatus.BAD_REQUEST, "An item appears more than once"),
    REVIEW_RATING_OUT_OF_RANGE(HttpStatus.BAD_REQUEST, "Rating must be from {min} to {max}"),
    REVIEW_ORDER_NOT_COMPLETED(HttpStatus.CONFLICT, "Only completed orders can be reviewed"),
    REVIEW_ALREADY_POSTED(HttpStatus.CONFLICT, "One or more items are already reviewed"),

    // Images
    UNSUPPORTED_IMAGE_TYPE(HttpStatus.BAD_REQUEST, "Unsupported image type: {contentType}"),
    FILE_TOO_LARGE(HttpStatus.BAD_REQUEST, "File {fileName} exceeds maximum size of {maxMb} MB"),
    UPLOAD_NOT_OWNED(HttpStatus.FORBIDDEN, "You do not own this upload"),

    // Users and staff
    NOTHING_TO_UPDATE(HttpStatus.BAD_REQUEST, "Nothing to update"),
    INVALID_STATUS(HttpStatus.BAD_REQUEST, "Invalid status"),

    // Vouchers
    VOUCHER_CODE_ALREADY_EXISTS(HttpStatus.CONFLICT, "Voucher code already exists"),
    VOUCHER_ALREADY_CLAIMED(HttpStatus.CONFLICT, "Voucher already claimed"),
    VOUCHER_CLAIM_LIMIT_REACHED(HttpStatus.CONFLICT, "Voucher claim limit reached"),
    VOUCHER_EXPIRED(HttpStatus.BAD_REQUEST, "Voucher has expired"),
    VOUCHER_INACTIVE(HttpStatus.BAD_REQUEST, "Voucher is inactive"),
    VOUCHER_NOT_OWNED(HttpStatus.FORBIDDEN, "You do not own this voucher"),
    VOUCHER_NOT_USABLE(HttpStatus.BAD_REQUEST, "Voucher is not usable"),
    UNSUPPORTED_VOUCHER_TYPE(HttpStatus.BAD_REQUEST, "Unsupported voucher type"),
    VOUCHER_TARGET_MISMATCH(HttpStatus.BAD_REQUEST, "Target does not match the voucher type"),
    INVALID_VOUCHER_PARAMS(HttpStatus.BAD_REQUEST, "Invalid voucher parameters");

    private final HttpStatus status;
    private final String defaultMessage;
}
