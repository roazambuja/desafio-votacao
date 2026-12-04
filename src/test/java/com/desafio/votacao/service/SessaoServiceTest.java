package com.desafio.votacao.service;

import com.desafio.votacao.dto.AbrirSessaoDTO;
import com.desafio.votacao.exception.ConflitoException;
import com.desafio.votacao.exception.RecursoNaoEncontradoException;
import com.desafio.votacao.model.Pauta;
import com.desafio.votacao.model.Sessao;
import com.desafio.votacao.repository.PautaRepository;
import com.desafio.votacao.repository.SessaoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

import java.time.Duration;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SessaoServiceTest {

    @Mock
    private SessaoRepository sessaoRepository;

    @Mock
    private PautaRepository pautaRepository;

    @InjectMocks
    private SessaoService sessaoService;

    private final UUID pautaId = UUID.randomUUID();

    private final AbrirSessaoDTO dto = new AbrirSessaoDTO(10);

    @Test
    void deveCriarSessaoComDuracaoPadrao() {
        var pauta = new Pauta("Pauta de teste");

        when(pautaRepository.findById(pautaId)).thenReturn(Optional.of(pauta));
        when(sessaoRepository.saveAndFlush(any(Sessao.class))).thenAnswer(invocacao -> invocacao.getArgument(0));

        var sessao = sessaoService.abrirSessao(pautaId, null);
        assertThat(Duration.between(sessao.getAbertura(), sessao.getFechamento()))
                .isEqualTo(Duration.ofMinutes(1));
        assertThat(sessao.getPauta()).isSameAs(pauta);
    }

    @Test
    void deveCriarSessaoComDuracaoInformada() {
        var pauta = new Pauta("Pauta de teste");

        when(pautaRepository.findById(pautaId)).thenReturn(Optional.of(pauta));
        when(sessaoRepository.saveAndFlush(any(Sessao.class))).thenAnswer(invocacao -> invocacao.getArgument(0));

        var sessao = sessaoService.abrirSessao(pautaId, dto);
        assertThat(Duration.between(sessao.getAbertura(), sessao.getFechamento()))
                .isEqualTo(Duration.ofMinutes(10));
        assertThat(sessao.getPauta()).isSameAs(pauta);
    }

    @Test
    void deveLancarExcecaoQuandoNaoEncontrarAPauta() {
        when(pautaRepository.findById(pautaId)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> sessaoService.abrirSessao(pautaId, dto))
                .isInstanceOf(RecursoNaoEncontradoException.class);
        verifyNoInteractions(sessaoRepository);
    }

    @Test
    void deveLancarExcecaoQuandoJaHouverSessaoParaAPauta() {
        var pauta = new Pauta("Pauta de teste");

        when(pautaRepository.findById(pautaId)).thenReturn(Optional.of(pauta));
        when(sessaoRepository.saveAndFlush(any(Sessao.class)))
                .thenThrow(new DataIntegrityViolationException("sessão duplicada"));

        assertThatThrownBy(() -> sessaoService.abrirSessao(pautaId, dto))
                .isInstanceOf(ConflitoException.class);
    }
}
