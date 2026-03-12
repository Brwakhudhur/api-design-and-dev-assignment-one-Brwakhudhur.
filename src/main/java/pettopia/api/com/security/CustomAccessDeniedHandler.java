package pettopia.api.com.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;
import pettopia.api.com.dtos.ApiErrorDTO;

import java.io.IOException;
import java.time.LocalDateTime;

/**
 * Custom handler for 403 Forbidden (Access Denied) responses.
 * Sends a JSON response instead of default HTML error page.
 *
 * Triggered when authenticated user lacks required roles.
 */
@Component
public class CustomAccessDeniedHandler implements AccessDeniedHandler {

    private final ObjectMapper objectMapper;

    public CustomAccessDeniedHandler() {
        this.objectMapper = new ObjectMapper();
        // Register JSR310 module to handle LocalDateTime serialization
        this.objectMapper.registerModule(new JavaTimeModule());
    }

    @Override
    public void handle(HttpServletRequest request,
                       HttpServletResponse response,
                       AccessDeniedException accessDeniedException) throws IOException, ServletException {

        // Prevent Tomcat from sending default error page
        response.reset();
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");

        // Add headers to prevent caching
        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setHeader("Expires", "0");

        ApiErrorDTO errorResponse = new ApiErrorDTO();
        errorResponse.setTimestamp(LocalDateTime.now());
        errorResponse.setStatus(403);
        errorResponse.setError("Forbidden");
        errorResponse.setMessage("Access denied. You do not have permission to access this resource. Required roles: ADMIN or MANAGER.");
        errorResponse.setPath(request.getRequestURI());

        String jsonResponse = objectMapper.writeValueAsString(errorResponse);
        response.getWriter().write(jsonResponse);
        response.getWriter().flush();
        response.getWriter().close();
    }
}

