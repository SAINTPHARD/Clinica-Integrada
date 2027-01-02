package br.com.clinicaintegrada.consulta.domain;

/** Situações possíveis de uma consulta na agenda médica. */
public enum StatusConsulta {

    // Reserva o horário do médico e permite reagendamento.
    AGENDADA,

    // Libera o horário e mantém o histórico do cancelamento.
    CANCELADA,

    // Registra que o atendimento foi concluído.
    REALIZADA
}
