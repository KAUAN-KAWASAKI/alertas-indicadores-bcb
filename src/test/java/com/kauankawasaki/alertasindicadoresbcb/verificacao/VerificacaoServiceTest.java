package com.kauankawasaki.alertasindicadoresbcb.verificacao;

import com.kauankawasaki.alertasindicadoresbcb.alerta.Alerta;
import com.kauankawasaki.alertasindicadoresbcb.alerta.AlertaRepository;
import com.kauankawasaki.alertasindicadoresbcb.alerta.Condicao;
import com.kauankawasaki.alertasindicadoresbcb.disparo.Disparo;
import com.kauankawasaki.alertasindicadoresbcb.disparo.DisparoRepository;
import com.kauankawasaki.alertasindicadoresbcb.indicador.IndicadorClient;
import com.kauankawasaki.alertasindicadoresbcb.indicador.IndicadorIndisponivelException;
import com.kauankawasaki.alertasindicadoresbcb.indicador.ValorIndicador;
import com.kauankawasaki.alertasindicadoresbcb.notificacao.Notificador;
import com.kauankawasaki.alertasindicadoresbcb.usuario.Usuario;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mail.MailSendException;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class VerificacaoServiceTest {

	AlertaRepository alertaRepository = mock(AlertaRepository.class);
	DisparoRepository disparoRepository = mock(DisparoRepository.class);
	IndicadorClient indicadorClient = mock(IndicadorClient.class);
	Notificador notificador = mock(Notificador.class);
	Clock relogio = Clock.fixed(Instant.parse("2026-11-28T15:00:00Z"), ZoneOffset.UTC);

	VerificacaoService service;
	Alerta selicAcima15;

	@BeforeEach
	void preparar() {
		service = new VerificacaoService(alertaRepository, disparoRepository, indicadorClient, notificador, relogio);
		Usuario usuario = new Usuario("Kauan", "kauan@exemplo.com", "hash");
		selicAcima15 = new Alerta(usuario, "selic", Condicao.ACIMA, new BigDecimal("15"));
		when(alertaRepository.findAllByAtivoTrue()).thenReturn(List.of(selicAcima15));
	}

	@Test
	void disparaQuandoOValorCruzaOLimite() {
		selicAndaEm("15.25");

		ResultadoVerificacao resultado = service.verificarTodos();

		assertThat(resultado).isEqualTo(new ResultadoVerificacao(1, 1, 0));
		assertThat(selicAcima15.isDisparado()).isTrue();
		assertThat(selicAcima15.getUltimoValor()).isEqualByComparingTo("15.25");
		verify(notificador).notificar(any(), any());
		verify(disparoRepository).save(any(Disparo.class));
	}

	@Test
	void naoMandaODuasVezesEnquantoContinuaAcima() {
		selicAndaEm("15.25");

		service.verificarTodos();
		ResultadoVerificacao segunda = service.verificarTodos();

		assertThat(segunda.disparados()).isZero();
		verify(notificador, times(1)).notificar(any(), any());
	}

	@Test
	void voltaAFicarArmadoQuandoOValorSaiDaFaixa() {
		selicAndaEm("15.25");
		service.verificarTodos();

		selicAndaEm("14.75");
		service.verificarTodos();
		assertThat(selicAcima15.isDisparado()).isFalse();

		selicAndaEm("15.50");
		service.verificarTodos();
		verify(notificador, times(2)).notificar(any(), any());
	}

	@Test
	void naoDisparaQuandoACondicaoNaoEAtendida() {
		selicAndaEm("14.75");

		ResultadoVerificacao resultado = service.verificarTodos();

		assertThat(resultado).isEqualTo(new ResultadoVerificacao(1, 0, 0));
		verify(notificador, never()).notificar(any(), any());
	}

	@Test
	void seOEmailFalhaTentaDeNovoNaProximaVerificacao() {
		selicAndaEm("15.25");
		doThrow(new MailSendException("SMTP fora do ar")).when(notificador).notificar(any(), any());

		ResultadoVerificacao resultado = service.verificarTodos();

		assertThat(resultado.falhas()).isEqualTo(1);
		assertThat(selicAcima15.isDisparado()).isFalse();
		verify(disparoRepository, never()).save(any());
	}

	@Test
	void apiDeIndicadoresForaDoArNaoDerrubaAVerificacao() {
		when(indicadorClient.buscarUltimo("selic")).thenThrow(new IndicadorIndisponivelException("selic", null));

		ResultadoVerificacao resultado = service.verificarTodos();

		assertThat(resultado).isEqualTo(new ResultadoVerificacao(0, 0, 1));
		verify(notificador, never()).notificar(any(), any());
	}

	private void selicAndaEm(String valor) {
		when(indicadorClient.buscarUltimo("selic"))
				.thenReturn(new ValorIndicador("selic", LocalDate.of(2026, 11, 27), new BigDecimal(valor)));
	}

}
