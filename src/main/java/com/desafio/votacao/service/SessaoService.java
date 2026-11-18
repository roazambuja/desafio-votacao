package com.desafio.votacao.service;

import com.desafio.votacao.dto.AbrirSessaoDTO;
import com.desafio.votacao.exception.ConflitoException;
import com.desafio.votacao.exception.RecursoNaoEncontradoException;
import com.desafio.votacao.model.Sessao;
import com.desafio.votacao.repository.PautaRepository;
import com.desafio.votacao.repository.SessaoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SessaoService {
    private final SessaoRepository sessaoRepository;
    private final PautaRepository pautaRepository;

    private static final long DURACAO_PADRAO = 1;

    public Sessao abrirSessao(UUID pautaID, AbrirSessaoDTO dto) {
        var pauta = pautaRepository.findById(pautaID)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Pauta não encontrada"));

        var duracao = (dto != null && dto.duracaoMinutos() != null)
                ? dto.duracaoMinutos()
                : DURACAO_PADRAO;

        var abertura = Instant.now();
        var sessao = new Sessao(pauta, abertura, abertura.plus(Duration.ofMinutes(duracao)));

        try {
            return sessaoRepository.saveAndFlush(sessao);
        } catch (DataIntegrityViolationException ex) {
            throw new ConflitoException("Já existe uma sessão aberta para esta pauta");
        }
    }
}
