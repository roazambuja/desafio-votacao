package com.desafio.votacao.dto;

import jakarta.validation.constraints.Positive;

public record AbrirSessaoDTO(
        @Positive(message = "A duração deve ser maior que zero")
        Integer duracaoMinutos
) {
}
