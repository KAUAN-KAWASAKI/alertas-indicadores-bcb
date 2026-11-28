package com.kauankawasaki.alertasindicadoresbcb.usuario;

public class CredenciaisInvalidasException extends RuntimeException {

	public CredenciaisInvalidasException() {
		// Mesma mensagem para e-mail inexistente e senha errada, para não revelar quais e-mails têm conta.
		super("E-mail ou senha incorretos");
	}

}
