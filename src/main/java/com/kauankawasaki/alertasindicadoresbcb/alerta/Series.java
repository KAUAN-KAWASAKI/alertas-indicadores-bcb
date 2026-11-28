package com.kauankawasaki.alertasindicadoresbcb.alerta;

import java.util.Locale;
import java.util.Set;

public final class Series {

	// As mesmas séries que a api-indicadores-bcb publica.
	public static final Set<String> SUPORTADAS = Set.of("selic", "ipca", "dolar");

	private Series() {
	}

	public static String validar(String serie) {
		String normalizada = serie == null ? "" : serie.trim().toLowerCase(Locale.ROOT);
		if (!SUPORTADAS.contains(normalizada)) {
			throw new SerieInvalidaException(serie);
		}
		return normalizada;
	}

}
