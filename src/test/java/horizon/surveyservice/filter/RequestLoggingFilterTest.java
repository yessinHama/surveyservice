package horizon.surveyservice.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.mockito.Mockito.*;

class RequestLoggingFilterTest {

    private RequestLoggingFilter requestLoggingFilter;
    private HttpServletRequest request;
    private HttpServletResponse response;
    private FilterChain filterChain;

    @BeforeEach
    void setUp() {
        requestLoggingFilter = new RequestLoggingFilter();
        request = mock(HttpServletRequest.class);
        response = mock(HttpServletResponse.class);
        filterChain = mock(FilterChain.class);
    }

    @Test
    void testDoFilterInternal_withRequestId() throws ServletException, IOException {
        // Arrange
        when(request.getHeader("X-Request-ID")).thenReturn("test-request-id");
        when(request.getMethod()).thenReturn("GET");
        when(request.getRequestURI()).thenReturn("/test");

        // Act
        requestLoggingFilter.doFilterInternal(request, response, filterChain);

        // Assert
        verify(response).setHeader("X-Request-ID", "test-request-id");
        verify(filterChain).doFilter(request, response);
    }

    @Test
    void testDoFilterInternal_withoutRequestId() throws ServletException, IOException {
        // Arrange
        when(request.getHeader("X-Request-ID")).thenReturn(null);
        when(request.getMethod()).thenReturn("POST");
        when(request.getRequestURI()).thenReturn("/no-id");

        // Act
        requestLoggingFilter.doFilterInternal(request, response, filterChain);

        // Assert
        verify(response).setHeader(eq("X-Request-ID"), anyString()); // doit générer un UUID
        verify(filterChain).doFilter(request, response);
    }

    @Test
    void testDoFilterInternal_withException() throws ServletException, IOException {
        // Arrange
        when(request.getHeader("X-Request-ID")).thenReturn("error-id");
        when(request.getMethod()).thenReturn("DELETE");
        when(request.getRequestURI()).thenReturn("/error");
        doThrow(new RuntimeException("Test exception")).when(filterChain).doFilter(request, response);

        try {
            // Act
            requestLoggingFilter.doFilterInternal(request, response, filterChain);
        } catch (RuntimeException e) {
            // Expected
        }

        // Assert : même si exception, on doit avoir mis le header
        verify(response).setHeader("X-Request-ID", "error-id");
    }
}
