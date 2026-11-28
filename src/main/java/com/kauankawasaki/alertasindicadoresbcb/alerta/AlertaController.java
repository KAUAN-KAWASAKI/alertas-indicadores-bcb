package com.kauankawasaki.alertasindicadoresbcb.alerta;

import com.kauankawasaki.alertasindicadoresbcb.disparo.DisparoResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/alertas")
@SecurityRequirement(name = "bearer")
public class AlertaController {

	private final AlertaService service;

	public AlertaController(AlertaService service) {
		this.service = service;
	}

	@GetMapping
	public List<AlertaResponse> listar(@AuthenticationPrincipal Jwt jwt) {
		return service.listar(usuarioId(jwt)).stream().map(AlertaResponse::de).toList();
	}

	@GetMapping("/{id}")
	public AlertaResponse buscar(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
		return AlertaResponse.de(service.buscar(id, usuarioId(jwt)));
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public AlertaResponse criar(@RequestBody @Valid AlertaRequest request, @AuthenticationPrincipal Jwt jwt) {
		return AlertaResponse.de(service.criar(usuarioId(jwt), request));
	}

	@PutMapping("/{id}")
	public AlertaResponse atualizar(@PathVariable Long id, @RequestBody @Valid AlertaRequest request,
			@AuthenticationPrincipal Jwt jwt) {
		return AlertaResponse.de(service.atualizar(id, usuarioId(jwt), request));
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void excluir(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
		service.excluir(id, usuarioId(jwt));
	}

	@GetMapping("/{id}/disparos")
	public List<DisparoResponse> disparos(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
		return service.disparos(id, usuarioId(jwt)).stream().map(DisparoResponse::de).toList();
	}

	// O "subject" do token é o id do usuário, gravado no login pelo TokenService.
	private Long usuarioId(Jwt jwt) {
		return Long.valueOf(jwt.getSubject());
	}

}
