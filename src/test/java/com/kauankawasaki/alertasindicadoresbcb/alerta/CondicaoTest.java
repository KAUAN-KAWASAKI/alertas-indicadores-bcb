package com.kauankawasaki.alertasindicadoresbcb.alerta;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class CondicaoTest {

	@Test
	void acimaSoQuandoPassaDoLimite() {
		assertThat(Condicao.ACIMA.atendida(new BigDecimal("15.25"), new BigDecimal("15"))).isTrue();
		assertThat(Condicao.ACIMA.atendida(new BigDecimal("15.00"), new BigDecimal("15"))).isFalse();
		assertThat(Condicao.ACIMA.atendida(new BigDecimal("14.75"), new BigDecimal("15"))).isFalse();
	}

	@Test
	void abaixoSoQuandoFicaMenorQueOLimite() {
		assertThat(Condicao.ABAIXO.atendida(new BigDecimal("5.39"), new BigDecimal("5.40"))).isTrue();
		assertThat(Condicao.ABAIXO.atendida(new BigDecimal("5.4000"), new BigDecimal("5.40"))).isFalse();
		assertThat(Condicao.ABAIXO.atendida(new BigDecimal("5.41"), new BigDecimal("5.40"))).isFalse();
	}

}
