package com.kauankawasaki.alertasindicadoresbcb.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration
public class RelogioConfig {

	// Um Clock como bean deixa os testes controlarem "que horas são".
	@Bean
	Clock relogio() {
		return Clock.systemUTC();
	}

}
