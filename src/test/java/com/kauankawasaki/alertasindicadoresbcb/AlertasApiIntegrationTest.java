package com.kauankawasaki.alertasindicadoresbcb;

import com.jayway.jsonpath.JsonPath;
import com.kauankawasaki.alertasindicadoresbcb.indicador.IndicadorClient;
import com.kauankawasaki.alertasindicadoresbcb.indicador.ValorIndicador;
import com.kauankawasaki.alertasindicadoresbcb.notificacao.Notificador;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Sobe um Postgres de verdade num container (Testcontainers) e testa a API de ponta a ponta.
// A api-indicadores-bcb e o envio de e-mail são simulados com mocks.
@SpringBootTest(properties = {
		"spring.cache.type=simple",
		"management.health.redis.enabled=false",
		"alertas.verificacao.cron=-",
		"alertas.verificacao.token=token-de-teste"
})
@AutoConfigureMockMvc
@Testcontainers
class AlertasApiIntegrationTest {

	@Container
	@ServiceConnection
	static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17-alpine");

	@Autowired
	MockMvc mockMvc;

	@Autowired
	JdbcTemplate jdbc;

	@MockitoBean
	IndicadorClient indicadorClient;

	@MockitoBean
	Notificador notificador;

	// Cada teste começa com o banco vazio, para um não interferir no outro.
	@BeforeEach
	void limparBanco() {
		jdbc.execute("TRUNCATE usuarios, alertas, disparos RESTART IDENTITY");
	}

	@Test
	void fluxoCompletoDeCadastroLoginEAlerta() throws Exception {
		String token = cadastrarELogar();

		String criado = mockMvc.perform(post("/alertas").header("Authorization", "Bearer " + token)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"serie": "SELIC", "condicao": "ACIMA", "limite": 15}
								"""))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.serie").value("selic"))
				.andExpect(jsonPath("$.ativo").value(true))
				.andExpect(jsonPath("$.disparado").value(false))
				.andReturn().getResponse().getContentAsString();
		Integer id = JsonPath.read(criado, "$.id");

		mockMvc.perform(get("/alertas").header("Authorization", "Bearer " + token))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(1));

		mockMvc.perform(put("/alertas/" + id).header("Authorization", "Bearer " + token)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"serie": "selic", "condicao": "ABAIXO", "limite": 14.5, "ativo": false}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.condicao").value("ABAIXO"))
				.andExpect(jsonPath("$.ativo").value(false));

		mockMvc.perform(delete("/alertas/" + id).header("Authorization", "Bearer " + token))
				.andExpect(status().isNoContent());
		mockMvc.perform(get("/alertas/" + id).header("Authorization", "Bearer " + token))
				.andExpect(status().isNotFound());
	}

	@Test
	void verificacaoDisparaEGuardaNoHistorico() throws Exception {
		String token = cadastrarELogar();
		Integer id = criarAlerta(token, "dolar", "ABAIXO", "5.40");
		when(indicadorClient.buscarUltimo("dolar"))
				.thenReturn(new ValorIndicador("dolar", LocalDate.of(2026, 11, 27), new BigDecimal("5.3100")));

		mockMvc.perform(post("/verificacoes").header("X-Cron-Token", "token-de-teste"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.disparados").value(1));

		verify(notificador).notificar(any(), any());
		mockMvc.perform(get("/alertas/" + id).header("Authorization", "Bearer " + token))
				.andExpect(jsonPath("$.disparado").value(true))
				.andExpect(jsonPath("$.ultimoValor").value(5.31));
		mockMvc.perform(get("/alertas/" + id + "/disparos").header("Authorization", "Bearer " + token))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(1))
				.andExpect(jsonPath("$[0].valor").value(5.31));
	}

	@Test
	void verificacaoSemOTokenCertoEhRecusada() throws Exception {
		mockMvc.perform(post("/verificacoes")).andExpect(status().isForbidden());
		mockMvc.perform(post("/verificacoes").header("X-Cron-Token", "chute")).andExpect(status().isForbidden());
	}

	@Test
	void usuarioNaoEnxergaAlertaDeOutroUsuario() throws Exception {
		String tokenDono = cadastrarELogar();
		Integer id = criarAlerta(tokenDono, "ipca", "ACIMA", "5");

		String tokenOutro = cadastrarELogar();
		mockMvc.perform(get("/alertas/" + id).header("Authorization", "Bearer " + tokenOutro))
				.andExpect(status().isNotFound());
		mockMvc.perform(delete("/alertas/" + id).header("Authorization", "Bearer " + tokenOutro))
				.andExpect(status().isNotFound());
		mockMvc.perform(get("/alertas").header("Authorization", "Bearer " + tokenOutro))
				.andExpect(jsonPath("$.length()").value(0));
	}

	@Test
	void rotasDeAlertaExigemToken() throws Exception {
		mockMvc.perform(get("/alertas")).andExpect(status().isUnauthorized());
		mockMvc.perform(get("/alertas").header("Authorization", "Bearer token-falso"))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void cadastroComEmailRepetidoDevolve409() throws Exception {
		String email = emailNovo();
		cadastrar(email);
		mockMvc.perform(post("/auth/cadastro").contentType(MediaType.APPLICATION_JSON)
						.content(corpoCadastro(email.toUpperCase())))
				.andExpect(status().isConflict());
	}

	@Test
	void loginComSenhaErradaDevolve401() throws Exception {
		String email = emailNovo();
		cadastrar(email);
		mockMvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"email": "%s", "senha": "senha-errada"}
								""".formatted(email)))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void dadosInvalidosDevolvem400ComOsCampos() throws Exception {
		String token = cadastrarELogar();
		mockMvc.perform(post("/alertas").header("Authorization", "Bearer " + token)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"serie": "selic", "limite": -1}
								"""))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.erros.condicao").exists())
				.andExpect(jsonPath("$.erros.limite").exists());

		mockMvc.perform(post("/alertas").header("Authorization", "Bearer " + token)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"serie": "bitcoin", "condicao": "ACIMA", "limite": 1}
								"""))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.title").value("Série inválida"));
	}

	@Test
	void cadaContaTemNoMaximoDezAlertas() throws Exception {
		String token = cadastrarELogar();
		for (int i = 0; i < 10; i++) {
			criarAlerta(token, "selic", "ACIMA", String.valueOf(10 + i));
		}
		mockMvc.perform(post("/alertas").header("Authorization", "Bearer " + token)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"serie": "selic", "condicao": "ACIMA", "limite": 30}
								"""))
				.andExpect(status().isUnprocessableContent());
	}

	private String cadastrarELogar() throws Exception {
		String email = emailNovo();
		cadastrar(email);
		String resposta = mockMvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"email": "%s", "senha": "senha-segura-123"}
								""".formatted(email)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.tipo").value("Bearer"))
				.andReturn().getResponse().getContentAsString();
		return JsonPath.read(resposta, "$.token");
	}

	private void cadastrar(String email) throws Exception {
		mockMvc.perform(post("/auth/cadastro").contentType(MediaType.APPLICATION_JSON).content(corpoCadastro(email)))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.email").value(email))
				.andExpect(jsonPath("$.senha").doesNotExist());
	}

	private Integer criarAlerta(String token, String serie, String condicao, String limite) throws Exception {
		String resposta = mockMvc.perform(post("/alertas").header("Authorization", "Bearer " + token)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"serie": "%s", "condicao": "%s", "limite": %s}
								""".formatted(serie, condicao, limite)))
				.andExpect(status().isCreated())
				.andReturn().getResponse().getContentAsString();
		return JsonPath.read(resposta, "$.id");
	}

	private String corpoCadastro(String email) {
		return """
				{"nome": "Pessoa Teste", "email": "%s", "senha": "senha-segura-123"}
				""".formatted(email);
	}

	private String emailNovo() {
		return "teste-" + UUID.randomUUID() + "@exemplo.com";
	}

}
