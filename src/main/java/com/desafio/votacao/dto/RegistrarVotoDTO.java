package com.desafio.votacao.dto;

import com.desafio.votacao.model.ValorVoto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record RegistrarVotoDTO(
        @NotBlank(message = "O id do associado é obrigatório")
        @Pattern(regexp = "\\d{11}", message = "O id do associado deve ter 11 dígitos numéricos")
        String associadoId,

        @NotNull(message = "O voto é obrigatório")
        ValorVoto valor
        ) {
}
