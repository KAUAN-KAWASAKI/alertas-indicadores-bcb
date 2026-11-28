package com.kauankawasaki.alertasindicadoresbcb.alerta;

import java.math.BigDecimal;
import java.time.Instant;

public record AlertaResponse(
		Long id,
		String serie,
		Condicao condicao,
		BigDecimal limite,
		boolean ativo,
		boolean disparado,
		BigDecimal ultimoValor,
		Instant ultimaVerificacao,
		Instant criadoEm) {

	public static AlertaResponse de(Alerta alerta) {
		return new AlertaResponse(alerta.getId(), alerta.getSerie(), alerta.getCondicao(), alerta.getLimite(),
				alerta.isAtivo(), alerta.isDisparado(), alerta.getUltimoValor(), alerta.getUltimaVerificacao(),
				alerta.getCriadoEm());
	}

}
