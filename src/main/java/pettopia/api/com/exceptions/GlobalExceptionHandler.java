package pettopia.api.com.exceptions;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.HttpMediaTypeNotAcceptableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import pettopia.api.com.dtos.ApiErrorDTO;

import java.time.LocalDateTime;
import java.util.List;

@ControllerAdvice
public class GlobalExceptionHandler {

    private static final List<String> SUPPORTED_FORMATS = List.of(
            MediaType.APPLICATION_JSON_VALUE,
            MediaType.APPLICATION_XML_VALUE,
            "application/pdf"
    );

    // 406 - wrong Accept header
    @ExceptionHandler(HttpMediaTypeNotAcceptableException.class)
    public ResponseEntity<ApiErrorDTO> handleNotAcceptable(HttpMediaTypeNotAcceptableException ex, HttpServletRequest req) {

        List<String> supported = ex.getSupportedMediaTypes() == null || ex.getSupportedMediaTypes().isEmpty()
                ? SUPPORTED_FORMATS
                : ex.getSupportedMediaTypes().stream().map(MediaType::toString).toList();

        ApiErrorDTO err = base(req, 406, "406 - Not Acceptable",
                "Unsupported 'Accept' header. Supported: " + supported);

        err.setSupported(supported);

        return ResponseEntity.status(HttpStatus.NOT_ACCEPTABLE).body(err);
    }

    // 404 - Resource not found (customer, product, etc.)
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiErrorDTO> handleResourceNotFound(ResourceNotFoundException ex, HttpServletRequest req) {
        ApiErrorDTO err = base(req, 404, "404 - Not Found", ex.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(err);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiErrorDTO> handleIllegalArgument(IllegalArgumentException ex, HttpServletRequest req) {
        ApiErrorDTO err = base(req, 400, "400 - Bad Request", ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(err);
    }


    // 500 - PDF failure
    @ExceptionHandler(PdfGenerationException.class)
    public ResponseEntity<ApiErrorDTO> handlePdfError(PdfGenerationException ex, HttpServletRequest req) {
        ApiErrorDTO err = base(req, 500, "500 - PDF Generation Failed", ex.getMessage());
        err.setSupported(SUPPORTED_FORMATS);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(err);
    }

    // 400 - type conversion errors (minPrice=abc, page=hello, etc.)
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiErrorDTO> handleTypeMismatch(MethodArgumentTypeMismatchException ex, HttpServletRequest req) {
        String expected = ex.getRequiredType() == null ? "unknown" : ex.getRequiredType().getSimpleName();
        String value = ex.getValue() == null ? "null" : ex.getValue().toString();

        ApiErrorDTO err = base(req, 400, "400 - Bad Request",
                "Invalid value for parameter '" + ex.getName() + "'. Expected " + expected + " but got '" + value + "'.");

        err.setDetails(List.of("parameter=" + ex.getName(), "expectedType=" + expected, "value=" + value));
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(err);
    }

    // 400 - validation errors from @Validated on query params (size=0, minRating=10, etc.)
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiErrorDTO> handleConstraintViolation(ConstraintViolationException ex, HttpServletRequest req) {

        List<String> details = ex.getConstraintViolations()
                .stream()
                .map(v -> v.getPropertyPath() + ": " + v.getMessage())
                .toList();

        ApiErrorDTO err = base(req, 400, "400 - Bad Request", "Validation failed for one or more parameters.");
        err.setDetails(details);

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(err);
    }

    // 400 - missing required parameter (if you ever set required=true on something)
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ApiErrorDTO> handleMissingParam(MissingServletRequestParameterException ex, HttpServletRequest req) {
        ApiErrorDTO err = base(req, 400, "400 - Bad Request",
                "Missing required parameter: " + ex.getParameterName());
        err.setDetails(List.of("missingParameter=" + ex.getParameterName()));
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(err);
    }

    // 400 - validation errors from @Valid on request body
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorDTO> handleValidationErrors(MethodArgumentNotValidException ex, HttpServletRequest req) {
        List<String> details = ex.getBindingResult().getFieldErrors()
                .stream()
                .map(e -> e.getField() + ": " + e.getDefaultMessage())
                .toList();

        ApiErrorDTO err = base(req, 400, "400 - Bad Request", "Validation failed for request body.");
        err.setDetails(details);

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(err);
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
