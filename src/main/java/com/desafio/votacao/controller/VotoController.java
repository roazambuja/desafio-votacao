package com.desafio.votacao.controller;

import com.desafio.votacao.dto.RegistrarVotoDTO;
import com.desafio.votacao.dto.VotoResponseDTO;
import com.desafio.votacao.service.VotoService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/pautas/{pautaId}/votos")
@RequiredArgsConstructor
public class VotoController {

    private final VotoService votoService;

    @Operation(summary = "Registrar voto em uma pauta",
            description = "Recebe o voto ('SIM' ou 'NAO') de um associado em uma pauta com sessão aberta. Cada associado pode votar apenas uma vez por pauta.")
    @PostMapping
    public ResponseEntity<VotoResponseDTO> votar(
            @PathVariable UUID pautaId,
            @RequestBody @Valid RegistrarVotoDTO dto) {

        var voto = votoService.registrarVoto(pautaId, dto);
        return ResponseEntity
                .created(URI.create("/pautas" + pautaId + "/votos"))
                .body(VotoResponseDTO.de(voto));  }
}
