package vn.moc.orderapi.errors;

import java.util.List;
import java.util.Map;
import org.hibernate.exception.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.core.PropertyReferenceException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.client.ResourceAccessException;
import vn.moc.orderapi.delivery.DeliveryException;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import vn.moc.orderapi.PaymentException;
import vn.moc.orderapi.security.InvalidRefreshTokenException;

// The single place that turns every exception into a ProblemDetail (RFC 9457, Content-Type application/problem+json).
// Extends ResponseEntityExceptionHandler: standard Spring MVC errors (broken JSON, wrong parameter type,
// unknown path...) are already handled; we only override or add what we need.
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // PostgreSQL constraint name -> message for the client (see V1__create_tables.sql).
    private static final Map<String, String> CONSTRAINT = Map.of(
            "menu_items_name_key", "An item with this name is already on the menu",
            "order_lines_menu_item_id_fkey", "The item is in an order and cannot be deleted");

    public record FieldProblem(String field, String message) {
    }

    // 400: @Valid failed. List each invalid field, without leaking internal class names.
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        List<FieldProblem> errors = ex.getBindingResult().getFieldErrors().stream()
                .map(e -> new FieldProblem(e.getField(), e.getDefaultMessage()))
                .toList();
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
                "There are " + errors.size() + " invalid fields");
        pd.setTitle("Invalid data");
        pd.setProperty("errors", errors);
        return ResponseEntity.badRequest().body(themRequestId(pd));
    }

    // 403: logged in but without enough permission. @PreAuthorize throws AccessDeniedException right inside the call to the
    // service, that is INSIDE the controller, so it arrives here before the Spring Security filter.
    // Without this handler, the Exception.class handler below catches it and returns 500.
    @ExceptionHandler(AccessDeniedException.class)
    public ProblemDetail notEnoughPermission(AccessDeniedException ex) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, "Your account has no permission to do this");
        pd.setTitle("Not enough permission");
        return themRequestId(pd);
    }

    // 401: the refresh token can no longer be used. The client must log in again.
    @ExceptionHandler(InvalidRefreshTokenException.class)
    public ProblemDetail invalidRefresh(InvalidRefreshTokenException ex) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED, ex.getMessage());
        pd.setTitle("Please log in again");
        return themRequestId(pd);
    }

    // 401: login failed. The same sentence for "no such account" and "wrong password",
    // so an outsider cannot probe which usernames exist.
    @ExceptionHandler(AuthenticationException.class)
    public ProblemDetail loginFailed(AuthenticationException ex) {
        log.info("Login failed: {}", ex.getClass().getSimpleName());
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED, "Wrong username or password");
        pd.setTitle("Login failed");
        return themRequestId(pd);
    }

    @ExceptionHandler(NotFoundException.class)
    public ProblemDetail notFound(NotFoundException ex) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        pd.setTitle("Not found");
        return themRequestId(pd);
    }

    @ExceptionHandler(ItemNotFoundException.class)
    public ProblemDetail missingItem(ItemNotFoundException ex) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.UNPROCESSABLE_CONTENT, ex.getMessage());
        pd.setTitle("Item does not exist");
        pd.setProperty("menuItemId", ex.getMenuItemId());
        return themRequestId(pd);
    }

    @ExceptionHandler(CannotCancelException.class)
    public ProblemDetail cannotCancel(CannotCancelException ex) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
        pd.setTitle("Cannot cancel the order");
        return themRequestId(pd);
    }

    // 502: the error is in the payment gateway behind us, not in the client's request.
    @ExceptionHandler(PaymentException.class)
    public ProblemDetail paymentError(PaymentException ex) {
        log.warn("Payment gateway error: {}", ex.getMessage());
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_GATEWAY, ex.getMessage());
        pd.setTitle("Payment gateway error");
        return themRequestId(pd);
    }

    // 502: the delivery service still returns a 5xx error after retrying (the RestClient lesson).
    @ExceptionHandler(DeliveryException.class)
    public ProblemDetail deliveryError(DeliveryException ex) {
        log.warn("Delivery service error: {}", ex.getMessage());
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_GATEWAY, ex.getMessage());
        pd.setTitle("Delivery service error");
        return themRequestId(pd);
    }

    // 504: no answer from another service within the allowed time (timeout, lost connection).
    // Do NOT say "the shipment was not created": a timeout only means the answer did not arrive in time. The other service may
    // have created the shipment already (the RestClient lesson). Calling again is safe because of the Idempotency-Key.
    @ExceptionHandler(ResourceAccessException.class)
    public ProblemDetail noReplyInTime(ResourceAccessException ex) {
        log.warn("The call to the external service failed: {}", ex.getMessage());
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.GATEWAY_TIMEOUT,
                "The delivery service did not answer in time. We do not know whether the shipment was created, please try again later");
        pd.setTitle("The external service did not respond");
        return themRequestId(pd);
    }

    // ?sort=doesNotExist: the client sent a field name that the entity does not have.
    @ExceptionHandler(PropertyReferenceException.class)
    public ProblemDetail badSort(PropertyReferenceException ex) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
                "Cannot sort by field '" + ex.getPropertyName() + "'");
        pd.setTitle("Invalid sort parameter");
        return themRequestId(pd);
    }

    // 409: the database refused because of a UNIQUE duplicate or a foreign key.
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail conflict(DataIntegrityViolationException ex) {
        String constraintName = ex.getCause() instanceof ConstraintViolationException c ? c.getConstraintName() : null;
        String detail = CONSTRAINT.getOrDefault(constraintName, "The data conflicts with existing data");
        log.warn("Violated constraint {}: {}", constraintName, detail);
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, detail);
        pd.setTitle("Data conflict");
        return themRequestId(pd);
    }

    // 500: every other error. Write the full stack trace to the log, but the client gets only a generic sentence and the request id.
    @ExceptionHandler(Exception.class)
    public ProblemDetail errorOnOtherThreadBefore(Exception ex) {
        log.error("Unexpected error", ex);
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR,
                "The server hit an error. Send the requestId to the shop for support.");
        pd.setTitle("Server error");
        return themRequestId(pd);
    }

    // Standard Spring MVC errors (broken JSON, wrong parameter type, unknown path...) all go through here:
    // add requestId to them like the errors above. The messages come from messages.properties.
    // Call super FIRST: for a few errors (like NoResourceFoundException), the body passed in is null and
    // ProblemDetail is created only inside super.
    @Override
    protected ResponseEntity<Object> handleExceptionInternal(Exception ex, Object body, HttpHeaders headers,
            HttpStatusCode statusCode, WebRequest request) {
        ResponseEntity<Object> result = super.handleExceptionInternal(ex, body, headers, statusCode, request);
        if (result != null && result.getBody() instanceof ProblemDetail pd) {
            themRequestId(pd);
        }
        return result;
    }

    // The request id that TimingFilter puts into the MDC: the client sends it back and we find the exact log lines.
    private ProblemDetail themRequestId(ProblemDetail pd) {
        String requestId = MDC.get("requestId");
        if (requestId != null) {
            pd.setProperty("requestId", requestId);
        }
        return pd;
    }
}
