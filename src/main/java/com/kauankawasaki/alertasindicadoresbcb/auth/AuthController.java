package com.kauankawasaki.alertasindicadoresbcb.auth;

import com.kauankawasaki.alertasindicadoresbcb.usuario.UsuarioService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthController {

	private final UsuarioService usuarioService;
	private final TokenService tokenService;

	public AuthController(UsuarioService usuarioService, TokenService tokenService) {
		this.usuarioService = usuarioService;
		this.tokenService = tokenService;
	}

	@PostMapping("/cadastro")
	@ResponseStatus(HttpStatus.CREATED)
	public UsuarioResponse cadastrar(@RequestBody @Valid CadastroRequest request) {
		return UsuarioResponse.de(usuarioService.cadastrar(request.nome(), request.email(), request.senha()));
	}

	@PostMapping("/login")
	public TokenResponse login(@RequestBody @Valid LoginRequest request) {
		return tokenService.gerar(usuarioService.autenticar(request.email(), request.senha()));
	}

	@GetMapping("/eu")
	@SecurityRequirement(name = "bearer")
	public UsuarioResponse eu(@AuthenticationPrincipal Jwt jwt) {
		return UsuarioResponse.de(usuarioService.buscar(Long.valueOf(jwt.getSubject())));
	}

}
