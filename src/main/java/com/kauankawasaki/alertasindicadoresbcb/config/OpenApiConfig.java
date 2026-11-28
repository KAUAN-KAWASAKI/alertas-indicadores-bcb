package com.kauankawasaki.alertasindicadoresbcb.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(info = @Info(
		title = "Alertas de Indicadores BCB",
		version = "1.0",
		description = "Crie uma conta, faça login e cadastre alertas para Selic, IPCA e dólar. "
				+ "Para testar aqui: faça o login, copie o token e clique em Authorize."))
@SecurityScheme(name = "bearer", type = SecuritySchemeType.HTTP, scheme = "bearer", bearerFormat = "JWT")
public class OpenApiConfig {
}
