package com.kauankawasaki.alertasindicadoresbcb.notificacao;

import com.kauankawasaki.alertasindicadoresbcb.alerta.Alerta;
import com.kauankawasaki.alertasindicadoresbcb.alerta.Condicao;
import com.kauankawasaki.alertasindicadoresbcb.indicador.ValorIndicador;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

import java.time.format.DateTimeFormatter;
import java.util.Map;

@Component
public class EmailNotificador implements Notificador {

	private static final Map<String, String> NOMES = Map.of(
			"selic", "Selic",
			"ipca", "IPCA",
			"dolar", "Dólar (PTAX)");

	private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

	private final JavaMailSender mailSender;
	private final String remetente;

	public EmailNotificador(JavaMailSender mailSender, @Value("${alertas.email.remetente}") String remetente) {
		this.mailSender = mailSender;
		this.remetente = remetente;
	}

	@Override
	public void notificar(Alerta alerta, ValorIndicador valor) {
		String nome = NOMES.getOrDefault(alerta.getSerie(), alerta.getSerie());
		String sentido = alerta.getCondicao() == Condicao.ACIMA ? "acima de" : "abaixo de";

		SimpleMailMessage mensagem = new SimpleMailMessage();
		mensagem.setFrom(remetente);
		mensagem.setTo(alerta.getUsuario().getEmail());
		mensagem.setSubject("Alerta: " + nome + " está " + sentido + " " + alerta.getLimite().toPlainString());
		mensagem.setText("""
				Olá, %s!

				O indicador %s ficou %s %s, como você pediu.

				Valor atual: %s (data de referência: %s)

				Você só recebe um novo aviso deste alerta depois que o valor sair dessa faixa e voltar a ela.

				Alertas de Indicadores BCB
				""".formatted(alerta.getUsuario().getNome(), nome, sentido, alerta.getLimite().toPlainString(),
				valor.valor().toPlainString(), valor.data().format(DATA)));
		mailSender.send(mensagem);
	}

}
