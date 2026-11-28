package com.kauankawasaki.alertasindicadoresbcb.verificacao;

import io.swagger.v3.oas.annotations.Hidden;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

@Hidden
@RestController
@RequestMapping("/verificacoes")
public class VerificacaoController {

	private final VerificacaoService service;
	private final byte[] tokenEsperado;

	public VerificacaoController(VerificacaoService service, @Value("${alertas.verificacao.token:}") String token) {
		this.service = service;
		this.tokenEsperado = token.getBytes(StandardCharsets.UTF_8);
	}

	@PostMapping
	public ResponseEntity<ResultadoVerificacao> verificar(
			@RequestHeader(name = "X-Cron-Token", required = false) String token) {
		if (tokenEsperado.length == 0 || token == null
				// Compara em tempo constante, para não dar pistas do token pelo tempo de resposta.
				|| !MessageDigest.isEqual(tokenEsperado, token.getBytes(StandardCharsets.UTF_8))) {
			return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
		}
		return ResponseEntity.ok(service.verificarTodos());
	}

}
