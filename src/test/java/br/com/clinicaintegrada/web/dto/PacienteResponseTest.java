package br.com.clinicaintegrada.web.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import br.com.clinicaintegrada.paciente.domain.Paciente;

class PacienteResponseTest {

    @Test
    void deveRetornarTodosOsCamposDoPaciente() {
        UUID id = UUID.randomUUID();
        LocalDate nascimento = LocalDate.of(1990, 5, 20);
        LocalDateTime criadoEm = LocalDateTime.of(2025, 3, 1, 9, 30);
        Paciente paciente = new Paciente(id, "Ana Silva", nascimento, "Feminino",
                "11999999999", "ana@example.com", "Rua A, 10", criadoEm);

        PacienteResponse esperado = new PacienteResponse(id, "Ana Silva", nascimento, "Feminino",
                "11999999999", "ana@example.com", "Rua A, 10", criadoEm);
        assertEquals(esperado, PacienteResponse.from(paciente));
    }
}
