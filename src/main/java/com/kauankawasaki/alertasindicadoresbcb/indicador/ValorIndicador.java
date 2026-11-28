package com.kauankawasaki.alertasindicadoresbcb.indicador;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

// Serializable porque este objeto é guardado no cache do Redis.
public record ValorIndicador(String serie, LocalDate data, BigDecimal valor) implements Serializable {
}
