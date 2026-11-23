package com.desafio.votacao.service;

import com.desafio.votacao.dto.CriarPautaDTO;
import com.desafio.votacao.dto.ResultadoResponseDTO;
import com.desafio.votacao.exception.ConflitoException;
import com.desafio.votacao.exception.RecursoNaoEncontradoException;
import com.desafio.votacao.model.Pauta;
import com.desafio.votacao.model.SituacaoVotacao;
import com.desafio.votacao.model.ValorVoto;
import com.desafio.votacao.repository.PautaRepository;
import com.desafio.votacao.repository.SessaoRepository;
import com.desafio.votacao.repository.VotoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PautaService {
    private final PautaRepository pautaRepository;
    private final SessaoRepository sessaoRepository;
    private final VotoRepository votoRepository;

    public Pauta criarPauta(CriarPautaDTO criarPautaDTO) {
        var entity = new Pauta(criarPautaDTO.titulo());
        return pautaRepository.save(entity);
    }

    public List<Pauta> listarPautas() {
        return pautaRepository.findAll();
    }

    public ResultadoResponseDTO apurarResultado(UUID pautaId) {
        var sessao = sessaoRepository.findByPautaPautaId(pautaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Não há sessão de votação para a pauta: " + pautaId));

        if (Instant.now().isBefore(sessao.getFechamento())) {
            throw new ConflitoException("O resultado só fica disponível após o encerramento da sessão de votação");
        }

        var totalSim = votoRepository.countByPautaPautaIdAndValor(pautaId, ValorVoto.SIM);
        var totalNao = votoRepository.countByPautaPautaIdAndValor(pautaId, ValorVoto.NAO);

        return new ResultadoResponseDTO(
                pautaId,
                sessao.getPauta().getTitulo(),
                totalSim,
                totalNao,
                totalSim + totalNao,
                definirSituacao(totalSim, totalNao));
    }

    private SituacaoVotacao definirSituacao(long totalSim, long totalNao) {
        if (totalSim > totalNao) {
            return SituacaoVotacao.APROVADA;
        }
        if (totalNao > totalSim) {
            return SituacaoVotacao.REPROVADA;
        }
        return SituacaoVotacao.EMPATE;
    }

}
