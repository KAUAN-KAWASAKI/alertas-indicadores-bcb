package com.kauankawasaki.alertasindicadoresbcb.erro;

import com.kauankawasaki.alertasindicadoresbcb.alerta.AlertaNaoEncontradoException;
import com.kauankawasaki.alertasindicadoresbcb.alerta.LimiteDeAlertasException;
import com.kauankawasaki.alertasindicadoresbcb.alerta.SerieInvalidaException;
import com.kauankawasaki.alertasindicadoresbcb.indicador.IndicadorIndisponivelException;
import com.kauankawasaki.alertasindicadoresbcb.usuario.CredenciaisInvalidasException;
import com.kauankawasaki.alertasindicadoresbcb.usuario.EmailJaCadastradoException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class ApiExceptionHandler {

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ProblemDetail tratarValidacao(MethodArgumentNotValidException e) {
		ProblemDetail problema = criar(HttpStatus.BAD_REQUEST, "Dados inválidos", "Confira os campos em 'erros'");
		Map<String, String> erros = new LinkedHashMap<>();
		e.getBindingResult().getFieldErrors()
				.forEach(erro -> erros.putIfAbsent(erro.getField(), erro.getDefaultMessage()));
		problema.setProperty("erros", erros);
		return problema;
	}

	@ExceptionHandler(SerieInvalidaException.class)
	public ProblemDetail tratarSerieInvalida(SerieInvalidaException e) {
		return criar(HttpStatus.BAD_REQUEST, "Série inválida", e.getMessage());
	}

	@ExceptionHandler(CredenciaisInvalidasException.class)
	public ProblemDetail tratarCredenciais(CredenciaisInvalidasException e) {
		return criar(HttpStatus.UNAUTHORIZED, "Não autorizado", e.getMessage());
	}

	@ExceptionHandler(AlertaNaoEncontradoException.class)
	public ProblemDetail tratarAlertaNaoEncontrado(AlertaNaoEncontradoException e) {
		return criar(HttpStatus.NOT_FOUND, "Alerta não encontrado", e.getMessage());
	}

	@ExceptionHandler(EmailJaCadastradoException.class)
	public ProblemDetail tratarEmailJaCadastrado(EmailJaCadastradoException e) {
		return criar(HttpStatus.CONFLICT, "E-mail já cadastrado", e.getMessage());
	}

	@ExceptionHandler(LimiteDeAlertasException.class)
	public ProblemDetail tratarLimite(LimiteDeAlertasException e) {
		return criar(HttpStatus.UNPROCESSABLE_CONTENT, "Limite de alertas", e.getMessage());
	}

	@ExceptionHandler(IndicadorIndisponivelException.class)
	public ProblemDetail tratarIndicadorIndisponivel(IndicadorIndisponivelException e) {
		return criar(HttpStatus.SERVICE_UNAVAILABLE, "Indicador indisponível", e.getMessage());
	}

	private ProblemDetail criar(HttpStatus status, String titulo, String detalhe) {
		ProblemDetail problema = ProblemDetail.forStatusAndDetail(status, detalhe);
		problema.setTitle(titulo);
		return problema;
	}

}
