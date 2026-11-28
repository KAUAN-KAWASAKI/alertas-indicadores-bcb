package com.kauankawasaki.alertasindicadoresbcb.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.nio.charset.StandardCharsets;
import java.time.Duration;

@ConfigurationProperties("alertas.jwt")
public record JwtProperties(String segredo, Duration validade) {

	public JwtProperties {
		// HS256 exige uma chave de pelo menos 256 bits (32 bytes).
		if (segredo == null || segredo.getBytes(StandardCharsets.UTF_8).length < 32) {
			throw new IllegalStateException("alertas.jwt.segredo (JWT_SECRET) precisa ter pelo menos 32 caracteres");
		}
		if (validade == null) {
			validade = Duration.ofHours(2);
		}
	}

}
