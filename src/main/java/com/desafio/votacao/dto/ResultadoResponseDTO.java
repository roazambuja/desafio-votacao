package com.desafio.votacao.dto;

import com.desafio.votacao.model.SituacaoVotacao;

import java.util.UUID;

public record ResultadoResponseDTO(
        UUID pautaId,
        String titulo,
        long totalSim,
        long totalNao,
        long totalVotos,
        SituacaoVotacao situacao
) {}