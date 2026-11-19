package com.desafio.votacao.dto;

import com.desafio.votacao.model.ValorVoto;
import com.desafio.votacao.model.Voto;

import java.util.UUID;

public record VotoResponseDTO(UUID votoId, UUID pautaId, String associadoId, ValorVoto valor) {

    public static VotoResponseDTO de(Voto voto) {
        return new VotoResponseDTO(
                voto.getVotoId(),
                voto.getPauta().getPautaId(),
                voto.getAssociadoId(),
                voto.getValor());
    }
}
