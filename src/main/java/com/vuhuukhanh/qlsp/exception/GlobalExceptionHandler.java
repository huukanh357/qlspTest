package com.vuhuukhanh.qlsp.exception;

import com.vuhuukhanh.qlsp.dto.common.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.core.convert.ConversionFailedException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MissingPathVariableException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

@RestControllerAdvice
@RequiredArgsConstructor
public class GlobalExceptionHandler {

    private final MessageSource messageSource;

    @ExceptionHandler(AppException.class)
    ResponseEntity<ApiResponse<Void>> handleAppException(AppException exception, Locale locale) {
        return response(exception.getErrorCode(), locale, exception.getArgs());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ApiResponse<Map<String, String>>> handleMethodArgumentNotValid(
            MethodArgumentNotValidException exception,
            Locale locale
    ) {
        return validationResponse(exception.getBindingResult().getFieldErrors(), locale);
    }

    @ExceptionHandler(BindException.class)
    ResponseEntity<ApiResponse<Map<String, String>>> handleBindException(BindException exception, Locale locale) {
        return bindingResponse(exception.getBindingResult().getFieldErrors(), locale);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    ResponseEntity<ApiResponse<Map<String, String>>> handleConstraintViolation(
            ConstraintViolationException exception,
            Locale locale
    ) {
        Map<String, String> errors = exception.getConstraintViolations().stream()
                .collect(Collectors.toMap(
                        violation -> violation.getPropertyPath().toString(),
                        ConstraintViolation::getMessage,
                        (oldValue, newValue) -> oldValue,
                        LinkedHashMap::new
                ));
        String joinedFields = String.join(", ", errors.keySet());
        String message = message(ErrorCode.CONSTRAINT_VIOLATION, locale, joinedFields);
        return ResponseEntity.status(ErrorCode.CONSTRAINT_VIOLATION.getHttpStatus())
                .body(new ApiResponse<>(ErrorCode.CONSTRAINT_VIOLATION.getCode(), message, errors));
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    ResponseEntity<ApiResponse<Void>> handleMethodArgumentTypeMismatch(
            MethodArgumentTypeMismatchException exception,
            Locale locale
    ) {
        if (LocalDate.class.equals(exception.getRequiredType())) {
            return response(ErrorCode.DATE_FORMAT_INVALID, locale, exception.getName());
        }
        return response(ErrorCode.TYPE_MISMATCH, locale, exception.getName());
    }

    @ExceptionHandler(ConversionFailedException.class)
    ResponseEntity<ApiResponse<Void>> handleConversionFailed(ConversionFailedException exception, Locale locale) {
        return response(ErrorCode.TYPE_MISMATCH, locale, exception.getValue());
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    ResponseEntity<ApiResponse<Void>> handleMissingServletRequestParameter(
            MissingServletRequestParameterException exception,
            Locale locale
    ) {
        return response(ErrorCode.MISSING_PARAMETER, locale, exception.getParameterName());
    }

    @ExceptionHandler(MissingPathVariableException.class)
    ResponseEntity<ApiResponse<Void>> handleMissingPathVariable(MissingPathVariableException exception, Locale locale) {
        return response(ErrorCode.MISSING_PATH_VARIABLE, locale, exception.getVariableName());
    }

    @ExceptionHandler(MissingServletRequestPartException.class)
    ResponseEntity<ApiResponse<Void>> handleMissingServletRequestPart(
            MissingServletRequestPartException exception,
            Locale locale
    ) {
        return response(ErrorCode.MISSING_REQUEST_PART, locale, exception.getRequestPartName());
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    ResponseEntity<ApiResponse<Void>> handleHttpMessageNotReadable(HttpMessageNotReadableException exception, Locale locale) {
        return response(ErrorCode.MALFORMED_REQUEST, locale);
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    ResponseEntity<ApiResponse<Void>> handleHttpRequestMethodNotSupported(
            HttpRequestMethodNotSupportedException exception,
            Locale locale
    ) {
        return response(ErrorCode.METHOD_NOT_SUPPORTED, locale, exception.getMethod());
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    ResponseEntity<ApiResponse<Void>> handleHttpMediaTypeNotSupported(
            HttpMediaTypeNotSupportedException exception,
            Locale locale
    ) {
        return response(ErrorCode.MEDIA_TYPE_NOT_SUPPORTED, locale, exception.getContentType());
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    ResponseEntity<ApiResponse<Void>> handleMaxUploadSizeExceeded(MaxUploadSizeExceededException exception, Locale locale) {
        return response(ErrorCode.MAX_UPLOAD_SIZE_EXCEEDED, locale);
    }

    @ExceptionHandler(MultipartException.class)
    ResponseEntity<ApiResponse<Void>> handleMultipart(MultipartException exception, Locale locale) {
        return response(ErrorCode.MULTIPART_ERROR, locale);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    ResponseEntity<ApiResponse<Void>> handleDataIntegrityViolation(DataIntegrityViolationException exception, Locale locale) {
        return response(ErrorCode.DATA_INTEGRITY_VIOLATION, locale);
    }

    @ExceptionHandler({NoResourceFoundException.class, NoHandlerFoundException.class})
    ResponseEntity<ApiResponse<Void>> handlePathNotFound(
            Exception exception,
            Locale locale,
            HttpServletRequest request
    ) {
        return response(ErrorCode.PATH_NOT_FOUND, locale, request.getRequestURI());
    }

    @ExceptionHandler(NullPointerException.class)
    ResponseEntity<ApiResponse<Void>> handleNullPointer(NullPointerException exception, Locale locale) {
        return response(ErrorCode.NULL_POINTER, locale);
    }

    private ResponseEntity<ApiResponse<Void>> response(ErrorCode errorCode, Locale locale, Object... args) {
        return ResponseEntity.status(errorCode.getHttpStatus())
                .body(new ApiResponse<>(errorCode.getCode(), message(errorCode, locale, args), null));
    }

    private ResponseEntity<ApiResponse<Map<String, String>>> validationResponse(
            Iterable<FieldError> fieldErrors,
            Locale locale
    ) {
        Map<String, String> errors = new LinkedHashMap<>();
        for (FieldError fieldError : fieldErrors) {
            errors.put(fieldError.getField(), fieldMessage(fieldError, locale));
        }
        String message = message(ErrorCode.VALIDATION_ERROR, locale);
        return ResponseEntity.badRequest()
                .body(new ApiResponse<>(ErrorCode.VALIDATION_ERROR.getCode(), message, errors));
    }

    private ResponseEntity<ApiResponse<Map<String, String>>> bindingResponse(
            Iterable<FieldError> fieldErrors,
            Locale locale
    ) {
        Map<String, String> errors = new LinkedHashMap<>();
        for (FieldError fieldError : fieldErrors) {
            errors.put(fieldError.getField(), fieldMessage(fieldError, locale));
        }
        String message = message(ErrorCode.BINDING_ERROR, locale);
        return ResponseEntity.badRequest()
                .body(new ApiResponse<>(ErrorCode.BINDING_ERROR.getCode(), message, errors));
    }

    private String fieldMessage(FieldError fieldError, Locale locale) {
        if (fieldError.isBindingFailure()) {
            return message(ErrorCode.TYPE_MISMATCH, locale, fieldError.getField());
        }
        return fieldError.getDefaultMessage();
    }

    private String message(ErrorCode errorCode, Locale locale, Object... args) {
        return messageSource.getMessage(errorCode.getMessageKey(), args, errorCode.getMessageKey(), locale);
    }
}
