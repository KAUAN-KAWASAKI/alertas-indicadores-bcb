package com.kauankawasaki.alertasindicadoresbcb.disparo;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public record DisparoResponse(Long id, BigDecimal valor, LocalDate dataIndicador, Instant disparadoEm) {

	public static DisparoResponse de(Disparo disparo) {
		return new DisparoResponse(disparo.getId(), disparo.getValor(), disparo.getDataIndicador(),
				disparo.getDisparadoEm());
	}

}
