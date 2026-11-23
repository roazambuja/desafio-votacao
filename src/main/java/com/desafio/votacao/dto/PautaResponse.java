package com.desafio.votacao.dto;

import com.desafio.votacao.model.Pauta;

import java.util.UUID;

public record PautaResponse(UUID pautaId, String titulo) {

    public static PautaResponse de(Pauta pauta) {
        return new PautaResponse(pauta.getPautaId(), pauta.getTitulo());
    }
}