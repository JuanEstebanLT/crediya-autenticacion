package co.com.crediya.api.config;

import org.junit.jupiter.api.Test;
import org.springframework.core.Ordered;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.web.filter.CorsFilter;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CorsConfigTest {
    private static final String ALLOWED_ORIGIN = "http://localhost:4200";

    @Test
    void testCorsFilter() throws Exception {
        var registration = new CorsConfig().corsFilter(List.of(ALLOWED_ORIGIN, "http://localhost:8080"));
        var response = preflight(registration.getFilter(), ALLOWED_ORIGIN, "POST");

        assertEquals(Ordered.HIGHEST_PRECEDENCE, registration.getOrder());
        assertEquals(200, response.getStatus());
        assertEquals(ALLOWED_ORIGIN, response.getHeader("Access-Control-Allow-Origin"));
        assertEquals("true", response.getHeader("Access-Control-Allow-Credentials"));
        assertEquals(List.of("POST", "GET"),
                List.of(response.getHeader("Access-Control-Allow-Methods").split(",")));
        assertEquals("Content-Type", response.getHeader("Access-Control-Allow-Headers"));
    }

    @Test
    void rejectsForeignOriginsAndUnsupportedMethods() throws Exception {
        CorsFilter filter = new CorsConfig().corsFilter(List.of(ALLOWED_ORIGIN)).getFilter();
        for (var response : List.of(preflight(filter, "http://foreign.example.test", "POST"),
                preflight(filter, ALLOWED_ORIGIN, "DELETE"))) {
            assertEquals(403, response.getStatus());
            assertNull(response.getHeader("Access-Control-Allow-Origin"));
            assertTrue(response.getContentAsString().contains("Invalid CORS request"));
        }
    }

    private MockHttpServletResponse preflight(CorsFilter filter, String origin, String method) throws Exception {
        var request = new MockHttpServletRequest("OPTIONS", "/api/v1/usuarios");
        request.addHeader("Origin", origin);
        request.addHeader("Access-Control-Request-Method", method);
        request.addHeader("Access-Control-Request-Headers", "Content-Type");
        var response = new MockHttpServletResponse();
        filter.doFilter(request, response, new MockFilterChain());
        return response;
    }
}
