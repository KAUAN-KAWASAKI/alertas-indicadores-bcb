package com.kauankawasaki.alertasindicadoresbcb.indicador;

import com.kauankawasaki.alertasindicadoresbcb.alerta.Series;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/indicadores")
@SecurityRequirement(name = "bearer")
public class IndicadorController {

	private final IndicadorClient client;

	public IndicadorController(IndicadorClient client) {
		this.client = client;
	}

	@GetMapping("/{serie}/atual")
	public ValorIndicador atual(@PathVariable String serie) {
		return client.buscarUltimo(Series.validar(serie));
	}

}
