package com.sluv.admin.session

import com.sluv.admin.session.dto.response.SessionResponse
import java.security.Principal
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController

@RestController
class SessionController {
    @GetMapping("/backoffice/session")
    fun session(principal: Principal): SessionResponse = SessionResponse(principal.name)
}
