package com.desafio.votacao.service;

import com.desafio.votacao.dto.RegistrarVotoDTO;
import com.desafio.votacao.exception.ConflitoException;
import com.desafio.votacao.exception.RecursoNaoEncontradoException;
import com.desafio.votacao.exception.SessaoEncerradaException;
import com.desafio.votacao.model.Pauta;
import com.desafio.votacao.model.Sessao;
import com.desafio.votacao.model.ValorVoto;
import com.desafio.votacao.model.Voto;
import com.desafio.votacao.repository.SessaoRepository;
import com.desafio.votacao.repository.VotoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
public class VotoServiceTest {

    @Mock
    private SessaoRepository sessaoRepository;

    @Mock
    private VotoRepository votoRepository;

    @InjectMocks
    private VotoService votoService;

    private final UUID pautaId = UUID.randomUUID();
    private final RegistrarVotoDTO dto = new RegistrarVotoDTO("00100200345", ValorVoto.SIM);

    @Test
    void deveRegistrarVotoEmSessaoAberta() {
        var sessao = sessaoComFechamento(Instant.now().plus(Duration.ofMinutes(5)));
        when(sessaoRepository.findByPautaPautaId(pautaId)).thenReturn(Optional.of(sessao));
        when(votoRepository.saveAndFlush(any(Voto.class))).thenAnswer(invocacao -> invocacao.getArgument(0));

        var voto = votoService.registrarVoto(pautaId, dto);

        assertThat(voto.getAssociadoId()).isEqualTo("00100200345");
        assertThat(voto.getValor()).isEqualTo(ValorVoto.SIM);
        verify(votoRepository).saveAndFlush(any(Voto.class));
    }

    @Test
    void deveLancarExcecaoQuandoNaoExisteSessaoParaAPauta() {
        when(sessaoRepository.findByPautaPautaId(pautaId)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> votoService.registrarVoto(pautaId, dto))
                .isInstanceOf(RecursoNaoEncontradoException.class);
        verifyNoInteractions(votoRepository);
    }

    @Test
    void deveLancarExcecaoQuandoSessaoJaEncerrou() {
        var sessao = sessaoComFechamento(Instant.now().minus(Duration.ofMinutes(1)));
        when(sessaoRepository.findByPautaPautaId(pautaId)).thenReturn(Optional.of(sessao));

        assertThatThrownBy(() -> votoService.registrarVoto(pautaId, dto))
                .isInstanceOf(SessaoEncerradaException.class);

        verifyNoInteractions(votoRepository);
    }

    @Test
    void deveLancarConflitoQuandoAssociadoJaVotouNaPauta() {
        var sessao = sessaoComFechamento(Instant.now().plus(Duration.ofMinutes(5)));
        when(sessaoRepository.findByPautaPautaId(pautaId)).thenReturn(Optional.of(sessao));
        when(votoRepository.saveAndFlush(any(Voto.class)))
                .thenThrow(new DataIntegrityViolationException("voto duplicado"));

        assertThatThrownBy(() -> votoService.registrarVoto(pautaId, dto))
                .isInstanceOf(ConflitoException.class);
    }

    private Sessao sessaoComFechamento(Instant fechamento) {
        return new Sessao(new Pauta("Pauta de teste"), fechamento.minus(Duration.ofMinutes(1)), fechamento);
    }
}
