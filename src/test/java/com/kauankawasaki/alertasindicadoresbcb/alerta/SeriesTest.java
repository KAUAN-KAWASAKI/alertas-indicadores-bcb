package com.kauankawasaki.alertasindicadoresbcb.alerta;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SeriesTest {

	@Test
	void aceitaSerieConhecidaIgnorandoMaiusculasEEspacos() {
		assertThat(Series.validar(" SELIC ")).isEqualTo("selic");
	}

	@Test
	void recusaSerieDesconhecida() {
		assertThatThrownBy(() -> Series.validar("bitcoin"))
				.isInstanceOf(SerieInvalidaException.class)
				.hasMessageContaining("dolar, ipca, selic");
	}

}
