package com.sisqueslabs.identity.contexts.auth.transport.web;

import com.sisqueslabs.identity.contexts.auth.application.services.AuthApplicationService;
import com.sisqueslabs.identity.contexts.auth.domain.valueobjects.Email;
import com.sisqueslabs.identity.contexts.auth.transport.web.dto.LoginRequest;
import com.sisqueslabs.identity.contexts.auth.transport.web.dto.RefreshRequest;
import com.sisqueslabs.identity.contexts.auth.transport.web.dto.RegisterAccountRequest;
import com.sisqueslabs.identity.contexts.auth.transport.web.dto.RegisterAccountResponse;
import com.sisqueslabs.identity.contexts.auth.transport.web.dto.TokenResponse;
import com.sisqueslabs.identity.shared.domain.valueobjects.UserId;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Milestone-1 template endpoint (plan section 11): the register → project → publish-to-Kafka
 * pipeline this exercises is the one the rest of the event-sourcing series replicates. */
@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthApplicationService authApplicationService;

    public AuthController(AuthApplicationService authApplicationService) {
        this.authApplicationService = authApplicationService;
    }

    @PostMapping("/register")
    public ResponseEntity<RegisterAccountResponse> register(@Valid @RequestBody RegisterAccountRequest request) {
        UserId accountId = authApplicationService.register(new Email(request.email()), request.password());
        return ResponseEntity.status(HttpStatus.CREATED).body(new RegisterAccountResponse(accountId.value(), request.email()));
    }

    @PostMapping("/login")
    public ResponseEntity<TokenResponse> login(@Valid @RequestBody LoginRequest request) {
        AuthApplicationService.AuthResult result = authApplicationService.login(new Email(request.email()), request.password());
        return ResponseEntity.ok(new TokenResponse(result.accessToken(), result.refreshToken()));
    }

    @PostMapping("/refresh")
    public ResponseEntity<TokenResponse> refresh(@Valid @RequestBody RefreshRequest request) {
        AuthApplicationService.AuthResult result = authApplicationService.refresh(request.refreshToken());
        return ResponseEntity.ok(new TokenResponse(result.accessToken(), result.refreshToken()));
    }
}
