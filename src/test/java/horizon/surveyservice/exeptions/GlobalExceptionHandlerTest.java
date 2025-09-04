package horizon.surveyservice.exeptions;

import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;

import java.util.Collections;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;

    @BeforeEach
    void setUp() {
        handler = new GlobalExceptionHandler();
    }

    @Test
    void testHandleRuntimeException() {
        RuntimeException ex = new RuntimeException("runtime");
        ResponseEntity<Map<String, Object>> response = handler.handleRuntimeException(ex);

        assertThat(response.getStatusCodeValue()).isEqualTo(500);
        assertThat(response.getBody()).containsEntry("error", "Internal Server Error");
    }

    @Test
    void testHandleBadRequestException() {
        BadRequestException ex = new BadRequestException("bad request");
        ResponseEntity<Map<String, Object>> response = handler.handleBadRequestException(ex);

        assertThat(response.getStatusCodeValue()).isEqualTo(400);
        assertThat(response.getBody()).containsEntry("error", "Bad Request");
    }

    @Test
    void testHandleResourceNotFoundException() {
        ResourceNotFoundException ex = new ResourceNotFoundException("not found");
        ResponseEntity<Map<String, Object>> response = handler.handleResourceNotFoundException(ex);

        assertThat(response.getStatusCodeValue()).isEqualTo(404);
        assertThat(response.getBody()).containsEntry("error", "Not Found");
    }

    @Test
    void testHandleAccessDeniedException() {
        org.springframework.security.access.AccessDeniedException ex =
                new org.springframework.security.access.AccessDeniedException("denied");
        ResponseEntity<Map<String, Object>> response = handler.handleAccessDeniedException(ex);

        assertThat(response.getStatusCodeValue()).isEqualTo(403);
        assertThat(response.getBody()).containsEntry("error", "Access Denied");
    }

    @Test
    void testHandleSecurityException() {
        SecurityException ex = new SecurityException("security issue");
        ResponseEntity<Map<String, Object>> response = handler.handleSecurityException(ex);

        assertThat(response.getStatusCodeValue()).isEqualTo(403);
        assertThat(response.getBody()).containsEntry("error", "Security Error");
    }

    @Test
    void testHandleLockedException() {
        LockedException ex = new LockedException("locked resource");
        ResponseEntity<Map<String, Object>> response = handler.handleLockedException(ex);

        assertThat(response.getStatusCodeValue()).isEqualTo(403);
        assertThat(response.getBody()).containsEntry("error", "Forbidden");
    }

    @Test
    void testHandleIllegalArgumentException() {
        IllegalArgumentException ex = new IllegalArgumentException("bad arg");
        ResponseEntity<Map<String, Object>> response = handler.handleIllegalArgumentException(ex);

        assertThat(response.getStatusCodeValue()).isEqualTo(400);
        assertThat(response.getBody()).containsEntry("error", "Bad Request");
    }

    @Test
    void testHandleEntityNotFoundException() {
        EntityNotFoundException ex = new EntityNotFoundException("entity missing");
        ResponseEntity<Map<String, Object>> response = handler.handleEntityNotFoundException(ex);

        assertThat(response.getStatusCodeValue()).isEqualTo(404);
        assertThat(response.getBody()).containsEntry("error", "Not Found");
    }

    @Test
    void testHandleValidationException() {
        BindingResult bindingResult = mock(BindingResult.class);
        when(bindingResult.getFieldErrors()).thenReturn(
                Collections.singletonList(new FieldError("object", "field", "must not be null"))
        );

        MethodArgumentNotValidException ex =
                new MethodArgumentNotValidException(null, bindingResult);

        ResponseEntity<Map<String, Object>> response = handler.handleValidationExceptions(ex);

        assertThat(response.getStatusCodeValue()).isEqualTo(400);
        assertThat(response.getBody()).containsEntry("error", "Validation Failed");
        assertThat(response.getBody()).containsKey("fieldErrors");
    }

    @Test
    void testHandleGenericException() {
        Exception ex = new Exception("generic error");
        ResponseEntity<Map<String, Object>> response = handler.handleGenericException(ex);

        assertThat(response.getStatusCodeValue()).isEqualTo(500);
        assertThat(response.getBody()).containsEntry("error", "Internal Server Error");
    }
}
