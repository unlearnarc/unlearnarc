package com.unlearnarc.security.iam;

import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.RSASSASigner;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class IamTokenVerifierTest {

    private static final String ISSUER = "http://iam.test/realms/combine";
    private static final String AUDIENCE = "unlearnarc-api";
    private static KeyPair keys;
    private static KeyPair otherKeys;

    @BeforeAll
    static void generateKeys() throws Exception {
        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);
        keys = generator.generateKeyPair();
        otherKeys = generator.generateKeyPair();
    }

    private static IamTokenVerifier verifier(boolean requireVerifiedEmail) {
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withPublicKey((RSAPublicKey) keys.getPublic()).build();
        decoder.setJwtValidator(IamTokenVerifier.validators(ISSUER, AUDIENCE));
        return new IamTokenVerifier(decoder, requireVerifiedEmail);
    }

    private static String token(KeyPair signer, String issuer, List<String> audience, boolean verified, long expiresInSeconds) throws Exception {
        return token(signer, issuer, audience, verified, expiresInSeconds, List.of());
    }

    private static String token(KeyPair signer, String issuer, List<String> audience, boolean verified, long expiresInSeconds, List<String> roles) throws Exception {
        JWTClaimsSet claims = new JWTClaimsSet.Builder()
                .subject("user-1").issuer(issuer).audience(audience)
                .claim("email", "learner@example.test").claim("email_verified", verified).claim("name", "Learner One")
                .claim("realm_access", java.util.Map.of("roles", roles))
                .expirationTime(new Date(System.currentTimeMillis() + expiresInSeconds * 1000)).build();
        SignedJWT jwt = new SignedJWT(new JWSHeader(JWSAlgorithm.RS256), claims);
        jwt.sign(new RSASSASigner((RSAPrivateKey) signer.getPrivate()));
        return jwt.serialize();
    }

    @Test
    void acceptsAValidTokenFromTheRealm() throws Exception {
        IamIdentity identity = verifier(true).verify(token(keys, ISSUER, List.of(AUDIENCE), true, 300));
        assertEquals("learner@example.test", identity.email());
        assertEquals("Learner One", identity.name());
        assertEquals("user-1", identity.subject());
    }

    @Test
    void rejectsForgedExpiredAndMisdirectedTokens() throws Exception {
        IamTokenVerifier verifier = verifier(true);
        assertThrows(BadCredentialsException.class, () -> verifier.verify(token(otherKeys, ISSUER, List.of(AUDIENCE), true, 300)));
        assertThrows(BadCredentialsException.class, () -> verifier.verify(token(keys, ISSUER, List.of(AUDIENCE), true, -600)));
        assertThrows(BadCredentialsException.class, () -> verifier.verify(token(keys, "http://evil.test/realms/combine", List.of(AUDIENCE), true, 300)));
        assertThrows(BadCredentialsException.class, () -> verifier.verify(token(keys, ISSUER, List.of("accounts-api"), true, 300)));
        assertThrows(BadCredentialsException.class, () -> verifier.verify("not-a-token"));
        assertThrows(BadCredentialsException.class, () -> verifier.verify(null));
    }

    @Test
    void anUnverifiedEmailCannotBeMatchedToAnAccount() throws Exception {
        String unverified = token(keys, ISSUER, List.of(AUDIENCE), false, 300);
        assertThrows(BadCredentialsException.class, () -> verifier(true).verify(unverified));
        assertEquals("learner@example.test", verifier(false).verify(unverified).email());
    }

    @Test
    void isOffWithoutAnIssuer() {
        IamTokenVerifier off = new IamTokenVerifier("", AUDIENCE, true);
        assertFalse(off.isEnabled());
        assertThrows(IamTokenVerifier.IamDisabledException.class, () -> off.verify("anything"));
        assertTrue(verifier(true).isEnabled());
    }

    @Test
    void administratorsMustHoldTheAdminRoleButNeedNoVerifiedEmail() throws Exception {
        IamTokenVerifier verifier = verifier(true);
        IamIdentity admin = verifier.verifyAdmin(token(keys, ISSUER, List.of(AUDIENCE), false, 300, List.of("USER", "ADMIN")));
        assertTrue(admin.isAdmin());
        assertThrows(org.springframework.security.access.AccessDeniedException.class,
                () -> verifier.verifyAdmin(token(keys, ISSUER, List.of(AUDIENCE), true, 300, List.of("USER"))));
        assertThrows(org.springframework.security.access.AccessDeniedException.class,
                () -> verifier.verifyAdmin(token(keys, ISSUER, List.of(AUDIENCE), true, 300)));
        assertThrows(BadCredentialsException.class,
                () -> verifier.verifyAdmin(token(otherKeys, ISSUER, List.of(AUDIENCE), true, 300, List.of("ADMIN"))));
    }
}
