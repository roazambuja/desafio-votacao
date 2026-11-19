package com.desafio.votacao.service;


import com.desafio.votacao.dto.RegistrarVotoDTO;
import com.desafio.votacao.exception.ConflitoException;
import com.desafio.votacao.exception.RecursoNaoEncontradoException;
import com.desafio.votacao.exception.SessaoEncerradaException;
import com.desafio.votacao.model.Voto;
import com.desafio.votacao.repository.SessaoRepository;
import com.desafio.votacao.repository.VotoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class VotoService {
    private final SessaoRepository sessaoRepository;
    private final VotoRepository votoRepository;

    public Voto registrarVoto(UUID pautaId, RegistrarVotoDTO dto) {
        var sessao = sessaoRepository.findByPautaPautaId(pautaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Não há sessão de votação para a pauta: " + pautaId));

        if (!Instant.now().isBefore(sessao.getFechamento())) {
            throw new SessaoEncerradaException("A sessão de votação desta pauta já foi encerrada.");
        }

        var voto = new Voto(sessao.getPauta(), dto.associadoId(), dto.valor());

        try {
            return votoRepository.saveAndFlush(voto);
        } catch (DataIntegrityViolationException ex) {
            throw new ConflitoException("O associado já votou nessa pauta");
        }
    }
}
