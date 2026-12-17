package com.unlearnarc.security.iam;

import com.unlearnarc.common.ApiResponse;
import com.unlearnarc.security.jwt.JwtProperties;
import com.unlearnarc.security.jwt.JwtTokenProvider;
import com.unlearnarc.user.entity.User;
import com.unlearnarc.user.repository.UserRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Signs a learner in with their Combine account. The browser signs in with the IAM, then trades the
 * IAM access token here for UnlearnArc's own session tokens, so everything after sign-in works
 * exactly as it does for Google sign-in.
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/user-auth")
@RequiredArgsConstructor
public class IamAuthController {

    private final IamTokenVerifier verifier;
    private final UserRepository userRepository;
    private final JwtTokenProvider jwtTokenProvider;
    private final JwtProperties jwtProperties;

    public record IamLoginRequest(@NotBlank @Size(max = 8192) String accessToken) {}

    public record IamLoginResponse(
            String accessToken, String refreshToken, String tokenType, long expiresIn,
            String email, String role, String userId, String name, String profilePicture, boolean newUser) {}

    // Combine IAM student sign-in is paused in favor of Google OAuth2.
    /*
    @PostMapping("/iam")
    @Transactional
    public ResponseEntity<ApiResponse<IamLoginResponse>> signIn(@Valid @RequestBody IamLoginRequest request) {
        if (!verifier.isEnabled()) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(ApiResponse.error("Sign-in with Combine is not configured on this server."));
        }
        IamIdentity identity = verifier.verify(request.accessToken());

        boolean created = false;
        User user = userRepository.findByEmail(identity.email()).orElse(null);
        if (user == null) {
            user = userRepository.save(User.builder()
                    .name(displayName(identity))
                    .email(identity.email())
                    .profilePicture(identity.picture())
                    .authProvider(User.AuthProvider.LOCAL)
                    .region("UNKNOWN")
                    .rank(0L)
                    .points(0L)
                    .isActive(true)
                    .build());
            created = true;
        } else if (Boolean.FALSE.equals(user.getIsActive())) {
            // Unlike Google sign-in, this never reactivates a disabled account.
            throw new DisabledException("This account is disabled.");
        }

        log.info("[IAM] Session issued");
        return ResponseEntity.ok(ApiResponse.ok(new IamLoginResponse(
                jwtTokenProvider.generateUserAccessToken(user),
                jwtTokenProvider.generateUserRefreshToken(user),
                "Bearer",
                jwtProperties.getExpirationMs() / 1000,
                user.getEmail(), "USER", user.getId().toString(),
                user.getName() == null ? "" : user.getName().trim(),
                user.getProfilePicture(), created), "Login successful"));
    }
    */

    /** The IAM name, never the email address, which may be the username. */
    private static String displayName(IamIdentity identity) {
        String name = identity.name() == null ? "" : identity.name().trim();
        if (name.isEmpty()) return "Learner";
        return name.length() > 100 ? name.substring(0, 100) : name;
    }

    // Keeps a tampered or expired IAM token a plain 401 for the client.
    @org.springframework.web.bind.annotation.ExceptionHandler(BadCredentialsException.class)
    ResponseEntity<ApiResponse<Void>> unauthorized(BadCredentialsException e) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(ApiResponse.error(e.getMessage()));
    }

    @org.springframework.web.bind.annotation.ExceptionHandler(DisabledException.class)
    ResponseEntity<ApiResponse<Void>> disabled(DisabledException e) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ApiResponse.error(e.getMessage()));
    }
}
