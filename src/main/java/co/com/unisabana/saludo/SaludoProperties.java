package co.com.unisabana.saludo;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("saludo")
public record SaludoProperties(String entorno, String version, String pod) {
}
