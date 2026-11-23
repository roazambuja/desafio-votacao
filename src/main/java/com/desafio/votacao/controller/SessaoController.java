package com.desafio.votacao.controller;

import com.desafio.votacao.dto.AbrirSessaoDTO;
import com.desafio.votacao.dto.SessaoResponseDTO;
import com.desafio.votacao.model.Sessao;
import com.desafio.votacao.service.SessaoService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/pautas/{pautaId}/sessao")
@RequiredArgsConstructor
public class SessaoController {

    private final SessaoService sessaoService;

    @Operation(summary = "Abrir sessão de votação",
            description = "Abre uma sessão de votação para uma pauta existente. Caso a duração em minutos não seja informada, a sessão ficará aberta por 1 minuto por padrão.")
    @PostMapping
    public ResponseEntity<SessaoResponseDTO> abrirSessao(
            @PathVariable UUID pautaId,
            @RequestBody @Valid AbrirSessaoDTO abrirSessaoDTO) {

        Sessao sessao = sessaoService.abrirSessao(pautaId, abrirSessaoDTO);
        return ResponseEntity
                .created(URI.create("/pautas" + pautaId + "/sessao"))
                .body(SessaoResponseDTO.de(sessao));
    }
}
