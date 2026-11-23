package com.desafio.votacao.controller;

import com.desafio.votacao.dto.CriarPautaDTO;
import com.desafio.votacao.dto.ResultadoResponseDTO;
import com.desafio.votacao.model.Pauta;
import com.desafio.votacao.service.PautaService;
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

    @PostMapping
    public ResponseEntity<Pauta> criarPauta(@RequestBody @Valid CriarPautaDTO pautaDTO) {
        var pauta = pautaService.criarPauta(pautaDTO);

        return ResponseEntity
                .created(URI.create("/pautas/" + pauta.getPautaId()))
                .body(pauta);
    }

    @GetMapping
    public ResponseEntity<List<Pauta>> listarPautas() {
        var pautas = pautaService.listarPautas();
        return ResponseEntity.ok(pautas);
    }

    @GetMapping("/{pautaId}/resultado")
    public ResponseEntity<ResultadoResponseDTO> consultarResultado(@PathVariable UUID pautaId) {
        return ResponseEntity.ok(pautaService.apurarResultado(pautaId));
    }
}