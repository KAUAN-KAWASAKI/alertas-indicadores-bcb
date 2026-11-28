package com.kauankawasaki.alertasindicadoresbcb.alerta;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

public record AlertaRequest(
		@NotBlank String serie,
		@NotNull Condicao condicao,
		@NotNull @PositiveOrZero @Digits(integer = 8, fraction = 4) BigDecimal limite,
		Boolean ativo) {
}
