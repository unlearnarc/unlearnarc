package com.unlearnarc.security.iam;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * Verifies access tokens issued by the Combine IAM (Keycloak). The signature is checked against the
 * realm's published keys, together with issuer, audience and lifetime. Nothing is trusted from the
 * browser except the token itself.
 */
@Component
public class IamTokenVerifier {

    private static final int MAX_EMAIL_LENGTH = 150;

    private final JwtDecoder decoder;
    private final boolean requireVerifiedEmail;

    @Autowired
    public IamTokenVerifier(
            @Value("${app.iam.issuer:}") String issuer,
            @Value("${app.iam.audience:unlearnarc-api}") String audience,
            @Value("${app.iam.require-verified-email:true}") boolean requireVerifiedEmail) {
        this(issuer == null || issuer.isBlank() ? null : buildDecoder(issuer.replaceAll("/+$", ""), audience),
                requireVerifiedEmail);
    }

    /** Test seam: supply any decoder. A null decoder means sign-in with the IAM is switched off. */
    IamTokenVerifier(JwtDecoder decoder, boolean requireVerifiedEmail) {
        this.decoder = decoder;
        this.requireVerifiedEmail = requireVerifiedEmail;
    }

    public boolean isEnabled() {
        return decoder != null;
    }

    static NimbusJwtDecoder buildDecoder(String issuer, String audience) {
        NimbusJwtDecoder decoder = NimbusJwtDecoder
                .withJwkSetUri(issuer + "/protocol/openid-connect/certs")
                .jwsAlgorithm(SignatureAlgorithm.RS256)
                .build();
        decoder.setJwtValidator(validators(issuer, audience));
        return decoder;
    }

    static OAuth2TokenValidator<Jwt> validators(String issuer, String audience) {
        OAuth2TokenValidator<Jwt> audienceCheck = jwt -> jwt.getAudience() != null && jwt.getAudience().contains(audience)
                ? OAuth2TokenValidatorResult.success()
                : OAuth2TokenValidatorResult.failure(new OAuth2Error("invalid_token", "Token is not meant for UnlearnArc", null));
        return new DelegatingOAuth2TokenValidator<>(JwtValidators.createDefaultWithIssuer(issuer), audienceCheck);
    }

    /** Verifies a learner's token. The email must be verified when that is required. */
    public IamIdentity verify(String accessToken) {
        return verify(accessToken, requireVerifiedEmail);
    }

    /** Verifies an administrator's token: it must carry the ADMIN realm role granted in Combine. */
    public IamIdentity verifyAdmin(String accessToken) {
        IamIdentity identity = verify(accessToken, false);
        if (!identity.isAdmin()) throw new AccessDeniedException("Administrator access is required.");
        return identity;
    }

    private IamIdentity verify(String accessToken, boolean verifiedEmailNeeded) {
        if (decoder == null) throw new IamDisabledException();
        Jwt jwt;
        try {
            jwt = decoder.decode(accessToken == null ? "" : accessToken.trim());
        } catch (JwtException | IllegalArgumentException e) {
            throw new BadCredentialsException("The sign-in token is invalid or expired.");
        }
        String email = jwt.getClaimAsString("email");
        if (email == null || email.isBlank() || email.length() > MAX_EMAIL_LENGTH) {
            throw new BadCredentialsException("Your account has no usable email address.");
        }
        // An unverified address could belong to someone else, and accounts are matched by email.
        if (verifiedEmailNeeded && !Boolean.TRUE.equals(jwt.getClaimAsBoolean("email_verified"))) {
            throw new BadCredentialsException("Verify your email address with Combine, then sign in again.");
        }
        return new IamIdentity(jwt.getSubject(), email.trim(), jwt.getClaimAsString("name"), jwt.getClaimAsString("picture"), realmRoles(jwt));
    }

    @SuppressWarnings("unchecked")
    private static List<String> realmRoles(Jwt jwt) {
        Object access = jwt.getClaim("realm_access");
        if (access instanceof Map<?, ?> map && map.get("roles") instanceof Collection<?> roles) {
            return roles.stream().filter(String.class::isInstance).map(String.class::cast).toList();
        }
        return List.of();
    }

    public static class IamDisabledException extends RuntimeException {
        public IamDisabledException() {
            super("Sign-in with Combine is not configured on this server.");
        }
    }
}
