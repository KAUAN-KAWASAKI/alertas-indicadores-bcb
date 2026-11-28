package com.kauankawasaki.alertasindicadoresbcb.disparo;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DisparoRepository extends JpaRepository<Disparo, Long> {

	List<Disparo> findAllByAlertaIdOrderByDisparadoEmDesc(Long alertaId);

	void deleteAllByAlertaId(Long alertaId);

}
