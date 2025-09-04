package horizon.surveyservice.config;

import feign.RequestTemplate;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Collection;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FeignConfigTest {

    private FeignConfig feignConfig;

    @BeforeEach
    void setUp() {
        feignConfig = new FeignConfig();
    }

    /**
     * Cas 1 : Tous les headers valides sont présents et copiés correctement.
     */
    @Test
    void testRequestInterceptor_allHeadersCopied() {
        HttpServletRequest mockRequest = Mockito.mock(HttpServletRequest.class);

        // Définition des headers
        Enumeration<String> headerNames = Collections.enumeration(List.of(
                "X-Username", "X-User-Id", "X-Organization-Id",
                "X-Authorities", "X-User-Authorities",
                "Authorization", "Cookie", "Other-Header"
        ));

        Mockito.when(mockRequest.getHeaderNames()).thenReturn(headerNames);
        Mockito.when(mockRequest.getHeader("X-Username")).thenReturn("john_doe");
        Mockito.when(mockRequest.getHeader("X-User-Id")).thenReturn("42");
        Mockito.when(mockRequest.getHeader("X-Organization-Id")).thenReturn("1001");
        Mockito.when(mockRequest.getHeader("X-Authorities")).thenReturn("ADMIN,USER");
        Mockito.when(mockRequest.getHeader("X-User-Authorities")).thenReturn("READ,WRITE");
        Mockito.when(mockRequest.getHeader("Authorization")).thenReturn("Bearer token");
        Mockito.when(mockRequest.getHeader("Cookie")).thenReturn("SESSION=xyz123");
        Mockito.when(mockRequest.getHeader("Other-Header")).thenReturn("SHOULD_NOT_COPY");

        ServletRequestAttributes attributes = new ServletRequestAttributes(mockRequest);

        try (MockedStatic<RequestContextHolder> mocked = Mockito.mockStatic(RequestContextHolder.class)) {
            mocked.when(RequestContextHolder::getRequestAttributes).thenReturn(attributes);

            RequestTemplate template = new RequestTemplate();
            feignConfig.requestInterceptor().apply(template);

            // Vérifie les headers principaux
            assertEquals(List.of("john_doe"), template.headers().get("X-Username").stream().toList());
            assertEquals(List.of("john_doe"), template.headers().get("X-User-Name").stream().toList());
            assertEquals(List.of("42"), template.headers().get("X-User-Id").stream().toList());
            assertEquals(List.of("1001"), template.headers().get("X-Organization-Id").stream().toList());
            assertEquals(List.of("ADMIN,USER"), template.headers().get("X-Authorities").stream().toList());
            assertEquals(List.of("READ,WRITE"), template.headers().get("X-User-Authorities").stream().toList());
            assertEquals(List.of("Bearer token"), template.headers().get("Authorization").stream().toList());
            assertEquals(List.of("SESSION=xyz123"), template.headers().get("Cookie").stream().toList());

            // Vérifie que le header inconnu n'a PAS été copié
            assertFalse(template.headers().containsKey("Other-Header"));
        }
    }

    /**
     * Cas 2 : attributes = null → aucun header ajouté.
     */
    @Test
    void testRequestInterceptor_noAttributes() {
        try (MockedStatic<RequestContextHolder> mocked = Mockito.mockStatic(RequestContextHolder.class)) {
            mocked.when(RequestContextHolder::getRequestAttributes).thenReturn(null);

            RequestTemplate template = new RequestTemplate();
            feignConfig.requestInterceptor().apply(template);

            // Aucun header ne doit être ajouté
            assertTrue(template.headers().isEmpty(), "Template must be empty when no attributes exist");
        }
    }

    /**
     * Cas 3 : headers X- avec valeurs nulles → rien ne doit être ajouté.
     */
    @Test
    void testRequestInterceptor_headersWithNullValues() {
        HttpServletRequest mockRequest = Mockito.mock(HttpServletRequest.class);
        Enumeration<String> headerNames = Collections.enumeration(List.of("X-Username", "Authorization"));

        Mockito.when(mockRequest.getHeaderNames()).thenReturn(headerNames);
        Mockito.when(mockRequest.getHeader("X-Username")).thenReturn(null);
        Mockito.when(mockRequest.getHeader("Authorization")).thenReturn(null);

        ServletRequestAttributes attributes = new ServletRequestAttributes(mockRequest);

        try (MockedStatic<RequestContextHolder> mocked = Mockito.mockStatic(RequestContextHolder.class)) {
            mocked.when(RequestContextHolder::getRequestAttributes).thenReturn(attributes);

            RequestTemplate template = new RequestTemplate();
            feignConfig.requestInterceptor().apply(template);

            // Rien ne doit être copié
            assertFalse(template.headers().containsKey("X-Username"));
            assertFalse(template.headers().containsKey("Authorization"));
        }
    }

    /**
     * Cas 4 : un header inconnu seul → il doit être ignoré.
     */
    @Test
    void testRequestInterceptor_onlyUnknownHeader() {
        HttpServletRequest mockRequest = Mockito.mock(HttpServletRequest.class);
        Enumeration<String> headerNames = Collections.enumeration(List.of("Random-Header"));

        Mockito.when(mockRequest.getHeaderNames()).thenReturn(headerNames);
        Mockito.when(mockRequest.getHeader("Random-Header")).thenReturn("random_value");

        ServletRequestAttributes attributes = new ServletRequestAttributes(mockRequest);

        try (MockedStatic<RequestContextHolder> mocked = Mockito.mockStatic(RequestContextHolder.class)) {
            mocked.when(RequestContextHolder::getRequestAttributes).thenReturn(attributes);

            RequestTemplate template = new RequestTemplate();
            feignConfig.requestInterceptor().apply(template);

            // Ce header doit être ignoré
            assertFalse(template.headers().containsKey("Random-Header"));
        }
    }
}
