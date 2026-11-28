package com.kauankawasaki.alertasindicadoresbcb.disparo;

import com.kauankawasaki.alertasindicadoresbcb.alerta.Alerta;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

// Histórico: cada vez que um alerta mandou e-mail.
@Entity
@Table(name = "disparos")
public class Disparo {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "alerta_id")
	private Alerta alerta;

	@Column(precision = 12, scale = 4)
	private BigDecimal valor;

	@Column(name = "data_indicador")
	private LocalDate dataIndicador;

	@Column(name = "disparado_em")
	private Instant disparadoEm;

	protected Disparo() {
	}

	public Disparo(Alerta alerta, BigDecimal valor, LocalDate dataIndicador, Instant disparadoEm) {
		this.alerta = alerta;
		this.valor = valor;
		this.dataIndicador = dataIndicador;
		this.disparadoEm = disparadoEm;
	}

	public Long getId() {
		return id;
	}

	public Alerta getAlerta() {
		return alerta;
	}

	public BigDecimal getValor() {
		return valor;
	}

	public LocalDate getDataIndicador() {
		return dataIndicador;
	}

	public Instant getDisparadoEm() {
		return disparadoEm;
	}

}
