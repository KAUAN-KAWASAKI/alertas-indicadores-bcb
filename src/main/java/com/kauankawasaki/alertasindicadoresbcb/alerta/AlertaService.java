package com.kauankawasaki.alertasindicadoresbcb.alerta;

import com.kauankawasaki.alertasindicadoresbcb.disparo.Disparo;
import com.kauankawasaki.alertasindicadoresbcb.disparo.DisparoRepository;
import com.kauankawasaki.alertasindicadoresbcb.usuario.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AlertaService {

	static final int MAXIMO_POR_USUARIO = 10;

	private final AlertaRepository repository;
	private final UsuarioRepository usuarioRepository;
	private final DisparoRepository disparoRepository;

	public AlertaService(AlertaRepository repository, UsuarioRepository usuarioRepository,
			DisparoRepository disparoRepository) {
		this.repository = repository;
		this.usuarioRepository = usuarioRepository;
		this.disparoRepository = disparoRepository;
	}

	@Transactional(readOnly = true)
	public List<Alerta> listar(Long usuarioId) {
		return repository.findAllByUsuarioIdOrderByCriadoEmDesc(usuarioId);
	}

	@Transactional(readOnly = true)
	public Alerta buscar(Long id, Long usuarioId) {
		// Busca pelo id E pelo dono: o alerta de outra pessoa responde 404, como se não existisse.
		return repository.findByIdAndUsuarioId(id, usuarioId)
				.orElseThrow(() -> new AlertaNaoEncontradoException(id));
	}

	@Transactional
	public Alerta criar(Long usuarioId, AlertaRequest request) {
		if (repository.countByUsuarioId(usuarioId) >= MAXIMO_POR_USUARIO) {
			throw new LimiteDeAlertasException(MAXIMO_POR_USUARIO);
		}
		Alerta alerta = new Alerta(usuarioRepository.getReferenceById(usuarioId),
				Series.validar(request.serie()), request.condicao(), request.limite());
		return repository.save(alerta);
	}

	@Transactional
	public Alerta atualizar(Long id, Long usuarioId, AlertaRequest request) {
		Alerta alerta = buscar(id, usuarioId);
		boolean ativo = request.ativo() == null ? alerta.isAtivo() : request.ativo();
		alerta.atualizar(Series.validar(request.serie()), request.condicao(), request.limite(), ativo);
		return alerta;
	}

	@Transactional
	public void excluir(Long id, Long usuarioId) {
		Alerta alerta = buscar(id, usuarioId);
		disparoRepository.deleteAllByAlertaId(alerta.getId());
		repository.delete(alerta);
	}

	@Transactional(readOnly = true)
	public List<Disparo> disparos(Long id, Long usuarioId) {
		return disparoRepository.findAllByAlertaIdOrderByDisparadoEmDesc(buscar(id, usuarioId).getId());
	}

}
