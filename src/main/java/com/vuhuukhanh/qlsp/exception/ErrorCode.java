package com.vuhuukhanh.qlsp.exception;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
@AllArgsConstructor
public enum ErrorCode {

    VALIDATION_ERROR(1000, "error.validation", HttpStatus.BAD_REQUEST),
    DATA_NOT_FOUND(1001, "error.not_found", HttpStatus.NOT_FOUND),
    CATEGORY_NOT_FOUND(1002, "error.category.not_found", HttpStatus.NOT_FOUND),
    PRODUCT_NOT_FOUND(1003, "error.product.not_found", HttpStatus.NOT_FOUND),
    CATEGORY_CODE_DUPLICATE(1004, "error.category_code.duplicate", HttpStatus.CONFLICT),
    PRODUCT_CODE_DUPLICATE(1005, "error.product_code.duplicate", HttpStatus.CONFLICT),
    CATEGORY_IDS_REQUIRED(1006, "error.category_ids.required", HttpStatus.BAD_REQUEST),
    CATEGORY_IDS_INVALID(1007, "error.category_ids.invalid", HttpStatus.BAD_REQUEST),
    ID_REQUIRED(1008, "error.id.required", HttpStatus.BAD_REQUEST),
    FILE_EMPTY(1009, "error.file.empty", HttpStatus.BAD_REQUEST),
    FILE_STORE_FAILED(1010, "error.file.store", HttpStatus.INTERNAL_SERVER_ERROR),
    FILE_TYPE_INVALID(1029, "error.file.type_invalid", HttpStatus.BAD_REQUEST),
    BINDING_ERROR(1011, "error.binding", HttpStatus.BAD_REQUEST),
    TYPE_MISMATCH(1012, "error.type_mismatch", HttpStatus.BAD_REQUEST),
    MISSING_PARAMETER(1013, "error.missing_parameter", HttpStatus.BAD_REQUEST),
    MISSING_PATH_VARIABLE(1014, "error.missing_path_variable", HttpStatus.BAD_REQUEST),
    MISSING_REQUEST_PART(1015, "error.missing_request_part", HttpStatus.BAD_REQUEST),
    MALFORMED_REQUEST(1016, "error.malformed_request", HttpStatus.BAD_REQUEST),
    METHOD_NOT_SUPPORTED(1017, "error.method_not_supported", HttpStatus.METHOD_NOT_ALLOWED),
    MEDIA_TYPE_NOT_SUPPORTED(1018, "error.media_type_not_supported", HttpStatus.UNSUPPORTED_MEDIA_TYPE),
    MULTIPART_ERROR(1019, "error.multipart", HttpStatus.BAD_REQUEST),
    MAX_UPLOAD_SIZE_EXCEEDED(1020, "error.max_upload_size", HttpStatus.PAYLOAD_TOO_LARGE),
    DATA_INTEGRITY_VIOLATION(1021, "error.data_integrity", HttpStatus.CONFLICT),
    CONSTRAINT_VIOLATION(1022, "error.constraint_violation", HttpStatus.BAD_REQUEST),
    NULL_POINTER(1024, "error.null_pointer", HttpStatus.INTERNAL_SERVER_ERROR),
    INVALID_DATE_RANGE(1025, "error.invalid_date_range", HttpStatus.BAD_REQUEST),
    PATH_NOT_FOUND(1026, "error.path_not_found", HttpStatus.NOT_FOUND),
    PAGE_INVALID(1027, "error.page_invalid", HttpStatus.BAD_REQUEST),
    SIZE_INVALID(1028, "error.size_invalid", HttpStatus.BAD_REQUEST),
    DATE_FORMAT_INVALID(1030, "error.date_format.invalid", HttpStatus.BAD_REQUEST),
    EXPORT_FAILED(1031, "error.export.failed", HttpStatus.INTERNAL_SERVER_ERROR);

    private final int code;
    private final String messageKey;
    private final HttpStatus httpStatus;
}
