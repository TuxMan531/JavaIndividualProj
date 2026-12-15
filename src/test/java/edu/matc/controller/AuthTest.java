package edu.matc.controller;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTCreator;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.fasterxml.jackson.databind.ObjectMapper;
import edu.matc.auth.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.util.Base64;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

/** tests the id token checks w a local key pair so the tests can run offline */
class AuthTest {

    Auth auth;
    RSAPrivateKey privateKey;

    /** makes a new key pair FOR EACH test */
    @BeforeEach
    void setUp() throws Exception {
        KeyPair keyPair = makeKeyPair();
        privateKey = (RSAPrivateKey) keyPair.getPrivate();
        RSAPublicKey publicKey = (RSAPublicKey) keyPair.getPublic();

        // same shape as the jwks.json cognito has for a user pool
        Base64.Encoder encoder = Base64.getUrlEncoder().withoutPadding();
        String jwks = "{\"keys\":[{\"kid\":\"test-key\""
                + ",\"n\":\"" + encoder.encodeToString(publicKey.getModulus().toByteArray()) + "\""
                + ",\"e\":\"" + encoder.encodeToString(publicKey.getPublicExponent().toByteArray()) + "\"}]}";

        auth = new Auth();
        auth.clientId = "test-client";
        auth.region = "us-east-2";
        auth.poolId = "us-east-2_test";
        auth.jwks = new ObjectMapper().readValue(jwks, Keys.class);
    }

    /** verifies a good id token gets through and gives back the sub */
    @Test
    void acceptsGoodToken() throws IOException {
        assertEquals("test-sub", auth.validate(sign(goodToken())));
    }

    /** verifies a token from some other user pool is rejected */
    @Test
    void rejectsTokenFromAnotherPool() {
        String token = sign(goodToken().withIssuer("https://cognito-idp.us-east-2.amazonaws.com/us-east-2_other"));
        assertThrows(JWTVerificationException.class, () -> auth.validate(token));
    }

    /** verifies a token that was made for a different app client is rejected */
    @Test
    void rejectsTokenForAnotherClient() {
        String token = sign(goodToken().withAudience("another-client"));
        assertThrows(JWTVerificationException.class, () -> auth.validate(token));
    }

    /** verifies an access token can't be used in place of an id token */
    @Test
    void rejectsAccessToken() {
        String token = sign(goodToken().withClaim("token_use", "access"));
        assertThrows(JWTVerificationException.class, () -> auth.validate(token));
    }

    /** verifies a token that expired a minute ago is rejected */
    @Test
    void rejectsExpiredToken() {
        String token = sign(goodToken().withExpiresAt(new Date(System.currentTimeMillis() - 60000)));
        assertThrows(JWTVerificationException.class, () -> auth.validate(token));
    }

    /** verifies a token that never expires is rejected, the library lets that one through on its own */
    @Test
    void rejectsTokenWithoutExpiry() {
        String token = sign(tokenWithoutExpiry());
        assertThrows(JWTVerificationException.class, () -> auth.validate(token));
    }

    /** verifies a token signed with a different key gets rejected */
    @Test
    void rejectsTokenSignedWithAnotherKey() throws NoSuchAlgorithmException {
        RSAPrivateKey otherKey = (RSAPrivateKey) makeKeyPair().getPrivate();
        String token = goodToken().sign(Algorithm.RSA256(null, otherKey));
        assertThrows(JWTVerificationException.class, () -> auth.validate(token));
    }

    /** verifies a token w no signature at all is rejected */
    @Test
    void rejectsUnsignedToken() {
        String token = goodToken().sign(Algorithm.none());
        assertThrows(JWTVerificationException.class, () -> auth.validate(token));
    }

    /** @return a token w every claim Auth checks, good for another minute */
    private JWTCreator.Builder goodToken() {
        return tokenWithoutExpiry().withExpiresAt(new Date(System.currentTimeMillis() + 60000));
    }

    /** @return a token w every claim Auth checks except the expiry */
    private JWTCreator.Builder tokenWithoutExpiry() {
        return JWT.create()
                .withKeyId("test-key")
                .withIssuer("https://cognito-idp.us-east-2.amazonaws.com/us-east-2_test")
                .withAudience("test-client")
                .withSubject("test-sub")
                .withClaim("token_use", "id");
    }

    /**
     * signs a token with the key Auth knows about
     * @param token the token to sign
     * @return the signed token
     */
    private String sign(JWTCreator.Builder token) {
        return token.sign(Algorithm.RSA256(null, privateKey));
    }

    /**
     * makes a new rsa key pair, same kind of key cognito signs with
     * @return the key pair
     * @throws NoSuchAlgorithmException if rsa is unavailable
     */
    private KeyPair makeKeyPair() throws NoSuchAlgorithmException {
        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);
        return generator.generateKeyPair();
    }
}
