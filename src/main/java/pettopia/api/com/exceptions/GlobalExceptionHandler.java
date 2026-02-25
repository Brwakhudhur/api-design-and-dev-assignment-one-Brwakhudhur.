package pettopia.api.com.exceptions;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.*;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpMediaTypeNotAcceptableException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import pettopia.api.com.dtos.ApiErrorDTO;

import java.time.LocalDateTime;
import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final List<String> SUPPORTED_FORMATS = List.of(
            MediaType.APPLICATION_JSON_VALUE,
            MediaType.APPLICATION_XML_VALUE,
            "application/pdf"
    );

    @ExceptionHandler(HttpMediaTypeNotAcceptableException.class)
    public ResponseEntity<ApiErrorDTO> handleNotAcceptable(HttpMediaTypeNotAcceptableException ex, HttpServletRequest req) {
        String requested = req.getHeader("Accept");
        if (requested == null || requested.isBlank()) requested = "*/* (not provided)";

        List<String> supported = ex.getSupportedMediaTypes().stream().map(MediaType::toString).toList();
        if (supported.isEmpty()) supported = SUPPORTED_FORMATS;

        ApiErrorDTO err = base(req, 406, "Not Acceptable",
                "406 - Not Acceptable: requested 'Accept' header '" + requested + "' is not supported. Use one of: " + supported);
        err.setSupported(supported);

        return ResponseEntity.status(HttpStatus.NOT_ACCEPTABLE)
                .contentType(MediaType.APPLICATION_JSON)   // ✅ force body to be readable
                .body(err);
    }

    @ExceptionHandler(BindException.class)
    public ResponseEntity<ApiErrorDTO> handleBindException(BindException ex, HttpServletRequest req) {

        List<String> details = ex.getBindingResult().getFieldErrors().stream()
                .map(this::formatFieldError)
                .toList();

        ApiErrorDTO err = base(req, 400, "Bad Request",
                "Invalid query parameter(s). Please fix the fields in 'details'.");

        err.setDetails(details);

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .contentType(MediaType.APPLICATION_JSON)   // ✅ ensure Postman shows body
                .body(err);
    }

    // still useful if you ever validate direct @RequestParam (not using DTO)
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiErrorDTO> handleTypeMismatch(MethodArgumentTypeMismatchException ex, HttpServletRequest req) {
        String expected = ex.getRequiredType() == null ? "unknown" : ex.getRequiredType().getSimpleName();
        String value = ex.getValue() == null ? "null" : ex.getValue().toString();

        ApiErrorDTO err = base(req, 400, "Bad Request",
                "Invalid value for parameter '" + ex.getName() + "'. Expected " + expected + " but got '" + value + "'.");
        err.setDetails(List.of("parameter=" + ex.getName(), "expectedType=" + expected, "value=" + value));

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .contentType(MediaType.APPLICATION_JSON)
                .body(err);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiErrorDTO> handleConstraintViolation(ConstraintViolationException ex, HttpServletRequest req) {
        List<String> details = ex.getConstraintViolations().stream()
                .map(v -> v.getPropertyPath() + ": " + v.getMessage())
                .toList();

        ApiErrorDTO err = base(req, 400, "Bad Request", "Validation failed for one or more parameters.");
        err.setDetails(details);

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .contentType(MediaType.APPLICATION_JSON)
                .body(err);
    }

    private String formatFieldError(FieldError fe) {
        String rejected = fe.getRejectedValue() == null ? "null" : fe.getRejectedValue().toString();

        // If it's a type mismatch, Spring often sets code="typeMismatch"
        boolean typeMismatch = fe.getCode() != null && fe.getCode().toLowerCase().contains("typemismatch");


        if (typeMismatch) {
            return fe.getField() + ": invalid format. Expected " + fe.getField() + " as number (rejectedValue=" + rejected + ")";
        }


        String msg = fe.getDefaultMessage() == null ? "Invalid value" : fe.getDefaultMessage();
        return fe.getField() + ": " + msg + " (rejectedValue=" + rejected + ")";
    }


    private ApiErrorDTO base(HttpServletRequest req, int status, String error, String message) {
        ApiErrorDTO err = new ApiErrorDTO();
        err.setTimestamp(LocalDateTime.now());
        err.setStatus(status);
        err.setError(error);
        err.setMessage(message);
        err.setPath(req.getRequestURI());
        return err;
    }



}
