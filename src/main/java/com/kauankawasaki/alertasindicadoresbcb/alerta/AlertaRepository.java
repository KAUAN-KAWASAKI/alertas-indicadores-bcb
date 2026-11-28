package com.kauankawasaki.alertasindicadoresbcb.alerta;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AlertaRepository extends JpaRepository<Alerta, Long> {

	List<Alerta> findAllByUsuarioIdOrderByCriadoEmDesc(Long usuarioId);

	Optional<Alerta> findByIdAndUsuarioId(Long id, Long usuarioId);

	long countByUsuarioId(Long usuarioId);

	// Já traz o usuário junto, porque a verificação precisa do e-mail dele.
	@EntityGraph(attributePaths = "usuario")
	List<Alerta> findAllByAtivoTrue();

}
