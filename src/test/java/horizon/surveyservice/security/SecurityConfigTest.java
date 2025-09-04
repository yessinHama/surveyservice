package horizon.surveyservice.security;

import horizon.surveyservice.filter.RequestLoggingFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;

import java.io.PrintWriter;
import java.io.StringWriter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class SecurityConfigTest {

    private SecurityConfig securityConfig;

    @BeforeEach
    void setUp() {
        // Injection de mocks car les filtres ne sont pas utilisés dans ce test
        securityConfig = new SecurityConfig(mock(JwtRequestFilter.class), mock(RequestLoggingFilter.class));
    }

    @Test
    void jwtAuthenticationEntryPoint_writesJson401() throws Exception {
        AuthenticationEntryPoint entryPoint = securityConfig.jwtAuthenticationEntryPoint();

        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        StringWriter out = new StringWriter();

        when(request.getRequestURI()).thenReturn("/secure");
        when(response.getWriter()).thenReturn(new PrintWriter(out));

        // ✅ Utilisation d'une AuthenticationException
        entryPoint.commence(request, response, new AuthenticationException("Bad credentials") {});

        verify(response).setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        assertThat(out.toString())
                .contains("\"error\": \"Unauthorized\"")
                .contains("Bad credentials")
                .contains("/secure");
    }

    @Test
    void jwtAccessDeniedHandler_writesJson403() throws Exception {
        AccessDeniedHandler handler = securityConfig.jwtAccessDeniedHandler();

        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        StringWriter out = new StringWriter();

        when(request.getRequestURI()).thenReturn("/admin");
        when(response.getWriter()).thenReturn(new PrintWriter(out));

        // ✅ Utilisation d'une AccessDeniedException
        handler.handle(request, response, new AccessDeniedException("No rights"));

        verify(response).setStatus(HttpServletResponse.SC_FORBIDDEN);
        assertThat(out.toString())
                .contains("\"error\": \"Forbidden\"")
                .contains("No rights")
                .contains("/admin");
    }
}
