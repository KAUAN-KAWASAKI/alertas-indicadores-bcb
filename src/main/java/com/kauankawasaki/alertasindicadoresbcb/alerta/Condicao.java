package com.kauankawasaki.alertasindicadoresbcb.alerta;

import java.math.BigDecimal;

public enum Condicao {

	ACIMA {
		@Override
		public boolean atendida(BigDecimal valor, BigDecimal limite) {
			return valor.compareTo(limite) > 0;
		}
	},

	ABAIXO {
		@Override
		public boolean atendida(BigDecimal valor, BigDecimal limite) {
			return valor.compareTo(limite) < 0;
		}
	};

	public abstract boolean atendida(BigDecimal valor, BigDecimal limite);

}
