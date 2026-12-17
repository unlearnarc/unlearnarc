package com.unlearnarc.security.iam;

import com.unlearnarc.common.ApiResponse;
import com.unlearnarc.security.auth.dto.AuthResponse;
import com.unlearnarc.security.jwt.JwtTokenProvider;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Administrator sign-in with a Combine account. The IAM decides who is an administrator (the ADMIN realm
 * role); this server only checks the token and issues a short administrator session. There is no refresh:
 * when it ends the admin app signs in with Combine again, so removing the role takes effect within the hour.
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class IamAdminAuthController {

    private final IamTokenVerifier verifier;
    private final JwtTokenProvider jwtTokenProvider;

    @Value("${app.iam.admin-session-minutes:60}")
    private long sessionMinutes;

    @PostMapping("/iam")
    public ResponseEntity<ApiResponse<AuthResponse>> signIn(@Valid @RequestBody IamAuthController.IamLoginRequest request) {
        if (!verifier.isEnabled()) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(ApiResponse.error("Sign-in with Combine is not configured on this server."));
        }
        IamIdentity identity = verifier.verifyAdmin(request.accessToken());
        long ttlMs = sessionMinutes * 60_000;
        log.info("[IAM] Administrator session issued");
        return ResponseEntity.ok(ApiResponse.ok(AuthResponse.builder()
                .accessToken(jwtTokenProvider.generateIamAdminToken(identity.email(), ttlMs))
                .refreshToken("")
                .tokenType("Bearer")
                .expiresIn(ttlMs / 1000)
                .email(identity.email())
                .role("ADMIN")
                .build(), "Login successful"));
    }

    @ExceptionHandler(BadCredentialsException.class)
    ResponseEntity<ApiResponse<Void>> unauthorized(BadCredentialsException e) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(ApiResponse.error(e.getMessage()));
    }

    @ExceptionHandler(AccessDeniedException.class)
    ResponseEntity<ApiResponse<Void>> forbidden(AccessDeniedException e) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ApiResponse.error(e.getMessage()));
    }
}
