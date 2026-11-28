package com.kauankawasaki.alertasindicadoresbcb.indicador;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.time.Duration;

@Component
public class IndicadorClient {

	private final RestClient restClient;

	public IndicadorClient(@Value("${alertas.indicadores.url}") String url) {
		SimpleClientHttpRequestFactory fabrica = new SimpleClientHttpRequestFactory();
		fabrica.setConnectTimeout(Duration.ofSeconds(10));
		// A api-indicadores-bcb fica no plano gratuito do Render e pode levar ~1 minuto para acordar.
		fabrica.setReadTimeout(Duration.ofSeconds(90));
		this.restClient = RestClient.builder().baseUrl(url).requestFactory(fabrica).build();
	}

	@Cacheable(cacheNames = "ultimo-valor", key = "#serie")
	public ValorIndicador buscarUltimo(String serie) {
		try {
			ValorIndicador valor = restClient.get()
					.uri("/indicadores/{serie}/ultimo", serie)
					.retrieve()
					.body(ValorIndicador.class);
			if (valor == null || valor.valor() == null) {
				throw new IndicadorIndisponivelException(serie, null);
			}
			return valor;
		} catch (RestClientException e) {
			throw new IndicadorIndisponivelException(serie, e);
		}
	}

}
