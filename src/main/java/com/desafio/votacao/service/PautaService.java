package com.desafio.votacao.service;

import com.desafio.votacao.dto.CriarPautaDTO;
import com.desafio.votacao.model.Pauta;
import com.desafio.votacao.repository.PautaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PautaService {
    private final PautaRepository pautaRepository;

    public Pauta criarPauta(CriarPautaDTO criarPautaDTO) {
        var entity = new Pauta(criarPautaDTO.titulo());
        return pautaRepository.save(entity);
    }

    public List<Pauta> listarPautas() {
        return pautaRepository.findAll();
    }

}
