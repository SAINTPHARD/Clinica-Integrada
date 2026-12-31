package br.com.clinicaintegrada.web;

import java.net.URI;
import java.util.List;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.clinicaintegrada.paciente.domain.Paciente;
import br.com.clinicaintegrada.paciente.service.CadastroPacienteService;
import br.com.clinicaintegrada.paciente.service.ConsultaPacienteService;
import br.com.clinicaintegrada.web.dto.PacienteRequest;
import br.com.clinicaintegrada.web.dto.PacienteResponse;

/**
 * Controlador responsável por gerenciar as operações REST relacionadas a pacientes.
 */
@RestController
@RequestMapping("/api/pacientes")
public class PacienteController {

	private final ConsultaPacienteService consultaPacienteService;
	private final CadastroPacienteService cadastroPacienteService;

	// Construtor do controlador, injetando os serviços necessários.
	public PacienteController(
			ConsultaPacienteService consultaPacienteService,
			CadastroPacienteService cadastroPacienteService
	) {
		this.consultaPacienteService = consultaPacienteService;
		this.cadastroPacienteService = cadastroPacienteService;
	}

	// 1. Endpoint para cadastrar um novo paciente.
	@PostMapping
	public ResponseEntity<PacienteResponse> cadastrar(@RequestBody PacienteRequest request) {
		Paciente paciente = cadastroPacienteService.cadastrar(request.nomeCompleto());
		URI location = URI.create("/api/pacientes/" + paciente.getId());
		return ResponseEntity.created(location).body(PacienteResponse.from(paciente));
	}

	// 2. Endpoint para consultar um paciente pelo seu identificador único (UUID).
	@GetMapping("/{id}")
	public ResponseEntity<PacienteResponse> buscarPorId(@PathVariable UUID id) {
		return consultaPacienteService.buscarPorId(id)
				.map(PacienteResponse::from)
				.map(ResponseEntity::ok)
				.orElse(ResponseEntity.notFound().build());
	}

	// 3. Endpoint para listar todos os pacientes cadastrados.
	@GetMapping
	public ResponseEntity<List<PacienteResponse>> listarTodos() {
		List<PacienteResponse> pacientes = consultaPacienteService.listarTodos().stream()
				.map(PacienteResponse::from)
				.toList();
		return ResponseEntity.ok(pacientes);
	}

	// 4. Endpoint para atualizar os dados de um paciente existente.
	@PutMapping("/{id}")
	public ResponseEntity<PacienteResponse> atualizar(@PathVariable UUID id, @RequestBody PacienteRequest request) {
		Paciente pacienteAtualizado = cadastroPacienteService.atualizar(id, request.nomeCompleto());
		return ResponseEntity.ok(PacienteResponse.from(pacienteAtualizado));
	}

	// 5. Endpoint para excluir um paciente pelo seu identificador único (UUID).
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> excluir(@PathVariable UUID id) {
		cadastroPacienteService.excluir(id);
		return ResponseEntity.noContent().build();
	}
}