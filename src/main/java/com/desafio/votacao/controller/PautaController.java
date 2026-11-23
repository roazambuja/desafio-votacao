package com.desafio.votacao.controller;

import com.desafio.votacao.dto.CriarPautaDTO;
import com.desafio.votacao.dto.PautaResponse;
import com.desafio.votacao.dto.ResultadoResponseDTO;
import com.desafio.votacao.service.PautaService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/pautas")
@RequiredArgsConstructor
public class PautaController {

    private final PautaService pautaService;

    @Operation(summary = "Cadastrar nova pauta", description = "Cria uma nova pauta.")
    @PostMapping
    public ResponseEntity<PautaResponse> criarPauta(@RequestBody @Valid CriarPautaDTO pautaDTO) {
        var pauta = pautaService.criarPauta(pautaDTO);

        return ResponseEntity
                .created(URI.create("/pautas/" + pauta.getPautaId()))
                .body(PautaResponse.de(pauta));
    }

    @Operation(summary = "Listar todas as pautas", description = "Retorna uma lista com todas as pautas cadastradas.")
    @GetMapping
    public ResponseEntity<List<PautaResponse>> listarPautas() {
        var pautas = pautaService.listarPautas().stream()
                .map(PautaResponse::de)
                .toList();

        return ResponseEntity.ok(pautas);
    }

    @Operation(summary = "Consultar resultado da votação",
            description = "Contabiliza os votos 'SIM' e 'NAO' registrados para a pauta e retorna o placar final junto com o resultado.")
    @GetMapping("/{pautaId}/resultado")
    public ResponseEntity<ResultadoResponseDTO> consultarResultado(@PathVariable UUID pautaId) {
        return ResponseEntity.ok(pautaService.apurarResultado(pautaId));
    }
}