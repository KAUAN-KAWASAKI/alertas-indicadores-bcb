package com.kauankawasaki.alertasindicadoresbcb.alerta;

import com.kauankawasaki.alertasindicadoresbcb.usuario.Usuario;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "alertas")
public class Alerta {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "usuario_id")
	private Usuario usuario;

	private String serie;

	@Enumerated(EnumType.STRING)
	private Condicao condicao;

	@Column(precision = 12, scale = 4)
	private BigDecimal limite;

	private boolean ativo;

	// true enquanto a condição continua atendida depois de um disparo.
	// Evita mandar o mesmo e-mail a cada verificação: só dispara de novo depois que o valor voltar.
	private boolean disparado;

	@Column(name = "ultimo_valor", precision = 12, scale = 4)
	private BigDecimal ultimoValor;

	@Column(name = "ultima_verificacao")
	private Instant ultimaVerificacao;

	@Column(name = "criado_em")
	private Instant criadoEm;

	protected Alerta() {
	}

	public Alerta(Usuario usuario, String serie, Condicao condicao, BigDecimal limite) {
		this.usuario = usuario;
		this.serie = serie;
		this.condicao = condicao;
		this.limite = limite;
		this.ativo = true;
		this.criadoEm = Instant.now();
	}

	public void atualizar(String serie, Condicao condicao, BigDecimal limite, boolean ativo) {
		this.serie = serie;
		this.condicao = condicao;
		this.limite = limite;
		this.ativo = ativo;
		// Regra mudou: começa do zero, para poder disparar de novo.
		this.disparado = false;
	}

	public boolean condicaoAtendida(BigDecimal valor) {
		return condicao.atendida(valor, limite);
	}

	public void registrarVerificacao(BigDecimal valor, Instant quando) {
		this.ultimoValor = valor;
		this.ultimaVerificacao = quando;
	}

	public void marcarDisparado() {
		this.disparado = true;
	}

	public void rearmar() {
		this.disparado = false;
	}

	public Long getId() {
		return id;
	}

	public Usuario getUsuario() {
		return usuario;
	}

	public String getSerie() {
		return serie;
	}

	public Condicao getCondicao() {
		return condicao;
	}

	public BigDecimal getLimite() {
		return limite;
	}

	public boolean isAtivo() {
		return ativo;
	}

	public boolean isDisparado() {
		return disparado;
	}

	public BigDecimal getUltimoValor() {
		return ultimoValor;
	}

	public Instant getUltimaVerificacao() {
		return ultimaVerificacao;
	}

	public Instant getCriadoEm() {
		return criadoEm;
	}

}
