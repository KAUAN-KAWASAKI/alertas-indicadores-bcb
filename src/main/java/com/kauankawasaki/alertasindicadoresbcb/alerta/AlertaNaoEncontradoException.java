package com.kauankawasaki.alertasindicadoresbcb.alerta;

public class AlertaNaoEncontradoException extends RuntimeException {

	public AlertaNaoEncontradoException(Long id) {
		super("Alerta " + id + " não encontrado");
	}

}
