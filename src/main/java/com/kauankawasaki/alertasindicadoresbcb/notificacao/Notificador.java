package com.kauankawasaki.alertasindicadoresbcb.notificacao;

import com.kauankawasaki.alertasindicadoresbcb.alerta.Alerta;
import com.kauankawasaki.alertasindicadoresbcb.indicador.ValorIndicador;

// Interface para a verificação não depender de "como" o aviso é enviado (e para trocar por um mock nos testes).
public interface Notificador {

	void notificar(Alerta alerta, ValorIndicador valor);

}
