package com.kauankawasaki.alertasindicadoresbcb.alerta;

public class LimiteDeAlertasException extends RuntimeException {

	public LimiteDeAlertasException(int maximo) {
		super("Cada conta pode ter no máximo " + maximo + " alertas");
	}

}
