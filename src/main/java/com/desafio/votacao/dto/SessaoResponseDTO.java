package com.desafio.votacao.dto;

import com.desafio.votacao.model.Sessao;

import java.time.Instant;
import java.util.UUID;

public record SessaoResponseDTO(UUID sessaoId, UUID pautaId, Instant abertura, Instant fechamento) {

    public static SessaoResponseDTO de (Sessao sessao) {
        return new SessaoResponseDTO(
                sessao.getSessaoId(),
                sessao.getPauta().getPautaId(),
                sessao.getAbertura(),
                sessao.getFechamento());
    }
}