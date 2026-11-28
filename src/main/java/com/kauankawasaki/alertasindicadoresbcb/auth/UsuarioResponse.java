package com.kauankawasaki.alertasindicadoresbcb.auth;

import com.kauankawasaki.alertasindicadoresbcb.usuario.Usuario;

public record UsuarioResponse(Long id, String nome, String email) {

	public static UsuarioResponse de(Usuario usuario) {
		return new UsuarioResponse(usuario.getId(), usuario.getNome(), usuario.getEmail());
	}

}
