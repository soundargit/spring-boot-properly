package com.example.properly.validation;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.ElementKind;
import jakarta.validation.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/**
 * One error format for every endpoint: RFC 9457 ProblemDetail with an "errors" list.
 * Switched on by a property only so this module can show the before and the after.
 */
@RestControllerAdvice
@ConditionalOnProperty(name = "demo.problem-advice.enabled", havingValue = "true")
public class ApiProblemAdvice extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(ApiProblemAdvice.class);
    private static final String INVALID = "One or more fields are invalid.";

    /** @Valid @RequestBody failed. */
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        List<Map<String, String>> errors = new ArrayList<>();
        for (FieldError fe : ex.getBindingResult().getFieldErrors()) {
            errors.add(Map.of("field", fe.getField(), "message", String.valueOf(fe.getDefaultMessage())));
        }
        decorate(ex.getBody(), errors);
        return super.handleMethodArgumentNotValid(ex, headers, status, request);
    }

    /** A constrained @RequestParam, @PathVariable or header failed (Spring MVC's own method validation). */
    @Override
    protected ResponseEntity<Object> handleHandlerMethodValidationException(HandlerMethodValidationException ex,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        List<Map<String, String>> errors = new ArrayList<>();
        ex.getParameterValidationResults().forEach(result -> result.getResolvableErrors().forEach(e ->
                errors.add(Map.of("field", String.valueOf(result.getMethodParameter().getParameterName()),
                        "message", String.valueOf(e.getDefaultMessage())))));
        decorate(ex.getBody(), errors);
        return super.handleHandlerMethodValidationException(ex, headers, status, request);
    }

    /** @Validated beans (services, or a controller that still has @Validated) throw this one. */
    @ExceptionHandler(ConstraintViolationException.class)
    public ProblemDetail handleConstraintViolation(ConstraintViolationException ex) {
        List<Map<String, String>> errors = new ArrayList<>();
        for (ConstraintViolation<?> v : ex.getConstraintViolations()) {
            errors.add(Map.of("field", fieldName(v.getPropertyPath()), "message", v.getMessage()));
        }
        ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
        decorate(problem, errors);
        return problem;
    }

    /** Anything else: a 500 that says nothing about the internals. Log the detail, don't send it. */
    @ExceptionHandler(Exception.class)
    public ProblemDetail handleUnexpected(Exception ex) {
        log.error("Unhandled exception", ex);
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR,
                "Something went wrong on our side. Quote the trace ID when you contact us.");
        problem.setTitle("Internal error");
        return problem;
    }

    private static void decorate(ProblemDetail problem, List<Map<String, String>> errors) {
        List<Map<String, String>> sorted = new ArrayList<>(errors);
        sorted.sort(Comparator.comparing((Map<String, String> m) -> m.get("field")));
        problem.setTitle("Validation failed");
        problem.setDetail(INVALID);
        problem.setProperty("errors", sorted);
    }

    /** "pay.request.items[0].quantity" -> "items[0].quantity"; "recent.limit" -> "limit". */
    private static String fieldName(Path path) {
        List<Path.Node> nodes = new ArrayList<>();
        path.forEach(nodes::add);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < nodes.size(); i++) {
            Path.Node node = nodes.get(i);
            boolean lastNode = i == nodes.size() - 1;
            if (node.getKind() == ElementKind.METHOD) continue;
            if (node.getKind() == ElementKind.PARAMETER && !lastNode) continue;
            if (node.getKind() == ElementKind.CONTAINER_ELEMENT) continue;
            if (node.getName() == null) continue;
            if (!sb.isEmpty()) sb.append('.');
            sb.append(node.getName());
            Path.Node next = lastNode ? null : nodes.get(i + 1);
            if (next != null && next.getIndex() != null) sb.append('[').append(next.getIndex()).append(']');
        }
        return sb.toString();
    }
}
