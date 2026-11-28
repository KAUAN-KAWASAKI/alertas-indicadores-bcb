package com.kauankawasaki.alertasindicadoresbcb.verificacao;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class VerificacaoAgendada {

	private final VerificacaoService service;

	public VerificacaoAgendada(VerificacaoService service) {
		this.service = service;
	}

	// Por padrão roda a cada hora cheia. No plano gratuito do Render a API "dorme",
	// por isso o GitHub Actions também chama POST /verificacoes (veja .github/workflows/verificar.yml).
	@Scheduled(cron = "${alertas.verificacao.cron}", zone = "America/Sao_Paulo")
	public void executar() {
		service.verificarTodos();
	}

}
