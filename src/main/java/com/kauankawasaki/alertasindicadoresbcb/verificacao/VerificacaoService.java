package com.kauankawasaki.alertasindicadoresbcb.verificacao;

import com.kauankawasaki.alertasindicadoresbcb.alerta.Alerta;
import com.kauankawasaki.alertasindicadoresbcb.alerta.AlertaRepository;
import com.kauankawasaki.alertasindicadoresbcb.disparo.Disparo;
import com.kauankawasaki.alertasindicadoresbcb.disparo.DisparoRepository;
import com.kauankawasaki.alertasindicadoresbcb.indicador.IndicadorClient;
import com.kauankawasaki.alertasindicadoresbcb.indicador.IndicadorIndisponivelException;
import com.kauankawasaki.alertasindicadoresbcb.indicador.ValorIndicador;
import com.kauankawasaki.alertasindicadoresbcb.notificacao.Notificador;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class VerificacaoService {

	private static final Logger log = LoggerFactory.getLogger(VerificacaoService.class);

	private final AlertaRepository alertaRepository;
	private final DisparoRepository disparoRepository;
	private final IndicadorClient indicadorClient;
	private final Notificador notificador;
	private final Clock relogio;

	public VerificacaoService(AlertaRepository alertaRepository, DisparoRepository disparoRepository,
			IndicadorClient indicadorClient, Notificador notificador, Clock relogio) {
		this.alertaRepository = alertaRepository;
		this.disparoRepository = disparoRepository;
		this.indicadorClient = indicadorClient;
		this.notificador = notificador;
		this.relogio = relogio;
	}

	@Transactional
	public ResultadoVerificacao verificarTodos() {
		// Agrupa por série para consultar cada indicador uma vez só, mesmo com muitos alertas.
		Map<String, List<Alerta>> porSerie = alertaRepository.findAllByAtivoTrue().stream()
				.collect(Collectors.groupingBy(Alerta::getSerie));

		int verificados = 0;
		int disparados = 0;
		int falhas = 0;
		for (var grupo : porSerie.entrySet()) {
			ValorIndicador valor;
			try {
				valor = indicadorClient.buscarUltimo(grupo.getKey());
				if (valor == null || valor.valor() == null) {
					throw new IndicadorIndisponivelException(grupo.getKey(), null);
				}
			} catch (IndicadorIndisponivelException e) {
				log.warn("Pulando {} alerta(s) de {}: {}", grupo.getValue().size(), grupo.getKey(), e.getMessage());
				falhas += grupo.getValue().size();
				continue;
			}
			for (Alerta alerta : grupo.getValue()) {
				verificados++;
				switch (verificar(alerta, valor)) {
					case DISPAROU -> disparados++;
					case FALHOU -> falhas++;
					case NADA -> { }
				}
			}
		}
		log.info("Verificação concluída: {} verificados, {} disparados, {} falhas", verificados, disparados, falhas);
		return new ResultadoVerificacao(verificados, disparados, falhas);
	}

	Resultado verificar(Alerta alerta, ValorIndicador valor) {
		Instant agora = relogio.instant();
		alerta.registrarVerificacao(valor.valor(), agora);
		boolean atendida = alerta.condicaoAtendida(valor.valor());

		if (atendida && !alerta.isDisparado()) {
			try {
				notificador.notificar(alerta, valor);
			} catch (RuntimeException e) {
				// Não marca como disparado: na próxima verificação tenta mandar de novo.
				log.error("Falha ao enviar o aviso do alerta {}", alerta.getId(), e);
				return Resultado.FALHOU;
			}
			alerta.marcarDisparado();
			disparoRepository.save(new Disparo(alerta, valor.valor(), valor.data(), agora));
			return Resultado.DISPAROU;
		}
		if (!atendida && alerta.isDisparado()) {
			// O valor saiu da faixa: o alerta volta a ficar "armado" para a próxima vez.
			alerta.rearmar();
		}
		return Resultado.NADA;
	}

	enum Resultado { DISPAROU, NADA, FALHOU }

}
