package com.sluv.admin.session;

import java.security.Principal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SessionController {
    @GetMapping("/backoffice/session")
    public SessionResponse session(Principal principal) {
        return new SessionResponse(principal.getName());
    }
    public record SessionResponse(String email) {}
}
