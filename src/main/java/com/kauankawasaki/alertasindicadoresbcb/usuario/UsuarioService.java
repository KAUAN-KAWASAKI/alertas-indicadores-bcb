package com.kauankawasaki.alertasindicadoresbcb.usuario;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class UsuarioService {

	private final UsuarioRepository repository;
	private final PasswordEncoder passwordEncoder;

	public UsuarioService(UsuarioRepository repository, PasswordEncoder passwordEncoder) {
		this.repository = repository;
		this.passwordEncoder = passwordEncoder;
	}

	@Transactional
	public Usuario cadastrar(String nome, String email, String senha) {
		String emailNormalizado = normalizar(email);
		if (repository.existsByEmail(emailNormalizado)) {
			throw new EmailJaCadastradoException(emailNormalizado);
		}
		// A senha nunca é salva: só o hash BCrypt dela.
		return repository.save(new Usuario(nome.trim(), emailNormalizado, passwordEncoder.encode(senha)));
	}

	@Transactional(readOnly = true)
	public Usuario autenticar(String email, String senha) {
		Usuario usuario = repository.findByEmail(normalizar(email))
				.orElseThrow(CredenciaisInvalidasException::new);
		if (!passwordEncoder.matches(senha, usuario.getSenhaHash())) {
			throw new CredenciaisInvalidasException();
		}
		return usuario;
	}

	@Transactional(readOnly = true)
	public Usuario buscar(Long id) {
		return repository.findById(id).orElseThrow(CredenciaisInvalidasException::new);
	}

	private String normalizar(String email) {
		return email.trim().toLowerCase(Locale.ROOT);
	}

}
