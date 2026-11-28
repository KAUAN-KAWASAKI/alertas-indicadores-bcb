package com.kauankawasaki.alertasindicadoresbcb.indicador;

public class IndicadorIndisponivelException extends RuntimeException {

	public IndicadorIndisponivelException(String serie, Throwable causa) {
		super("Não foi possível consultar o valor de " + serie + " na api-indicadores-bcb", causa);
	}

}
