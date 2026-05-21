package com.traceability.solicitudes.infrastructure.security;

import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@Getter
public class KeyProvider {

    private RSAPublicKey publicKey;
    private RSAPrivateKey privateKey; // Only generated locally for testing/mock tokens if environment key is blank

    public KeyProvider(@Value("${security.jwt.public-key:}") String publicKeyBase64) {
        try {
            if (publicKeyBase64 == null || publicKeyBase64.isBlank()) {
                log.warn("==========================================================================================");
                log.warn("⚠️  SECURITY WARNING: [SECURITY_JWT_PUBLIC_KEY] variable is empty.");
                log.warn("⚡ Archetype Convention Addition: Generating a temporary RSA-2048 keypair for local testing.");
                log.warn("==========================================================================================");
                
                KeyPairGenerator kpg = KeyPairGenerator.getInstance("RSA");
                kpg.initialize(2048);
                KeyPair kp = kpg.generateKeyPair();
                
                this.publicKey = (RSAPublicKey) kp.getPublic();
                this.privateKey = (RSAPrivateKey) kp.getPrivate();
                
                String b64Public = Base64.getEncoder().encodeToString(this.publicKey.getEncoded());
                String b64Private = Base64.getEncoder().encodeToString(this.privateKey.getEncoded());
                
                log.info("📋 COPY & PASTE these temporary base64 values into your .env for persistent mock tokens:");
                log.info("🔑 SECURITY_JWT_PUBLIC_KEY={}", b64Public);
                log.info("🔒 SECURITY_JWT_PRIVATE_KEY={} (Useful for token generation scripts)", b64Private);
                log.info("==========================================================================================");
            } else {
                byte[] publicBytes = Base64.getDecoder().decode(publicKeyBase64.trim());
                X509EncodedKeySpec keySpec = new X509EncodedKeySpec(publicBytes);
                KeyFactory keyFactory = KeyFactory.getInstance("RSA");
                this.publicKey = (RSAPublicKey) keyFactory.generatePublic(keySpec);
                log.info("✅ Asymmetric RS256 Public Key loaded successfully from configuration.");
            }
        } catch (Exception e) {
            log.error("❌ Failed to parse or generate RSA KeyPair. Authentication filter will fail.", e);
            throw new RuntimeException(e);
        }
    }
}
