package com.portafolio.apibalanceo.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import java.security.KeyPair;
import java.security.KeyPairGenerator;

@Configuration
@EnableConfigurationProperties(RsaKeyProperties.class) // Habilita la carga de las claves
public class KeyPairConfig {

    @Bean
    public KeyPair keyPair() {
        try {
            // Genera el par de claves para desarrollo
            KeyPairGenerator kpg = KeyPairGenerator.getInstance("RSA");
            kpg.initialize(2048); // Tamaño de clave seguro
            return kpg.generateKeyPair();
        } catch (Exception e) {
            throw new IllegalStateException("Error al generar el par de claves RSA para JWT", e);
        }
    }
}