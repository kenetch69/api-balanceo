package com.portafolio.apibalanceo.security;

import org.springframework.boot.context.properties.ConfigurationProperties;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;

// Carga las propiedades "rsa.key" del archivo de propiedades
@ConfigurationProperties(prefix = "rsa.key")
public record RsaKeyProperties(
        RSAPublicKey publicKey,
        RSAPrivateKey privateKey) {
}