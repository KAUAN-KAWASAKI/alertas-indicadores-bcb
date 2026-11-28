package com.kauankawasaki.alertasindicadoresbcb.alerta;

public class SerieInvalidaException extends RuntimeException {

	public SerieInvalidaException(String serie) {
		super("Série '" + serie + "' não existe. Use uma destas: " + String.join(", ", Series.SUPORTADAS.stream().sorted().toList()));
	}

}
