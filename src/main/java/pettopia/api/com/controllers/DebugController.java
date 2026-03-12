package pettopia.api.com.controllers;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
@RestController
public class DebugController {

    @GetMapping("/api/whoami")
    public Map<String, Object> whoami(org.springframework.security.core.Authentication auth) {
        if (auth == null) return Map.of("authenticated", false);

        return Map.of(
                "authenticated", auth.isAuthenticated(),
                "name", auth.getName(),
                "authorities", auth.getAuthorities().stream().map(Object::toString).toList()
        );
    }
}
