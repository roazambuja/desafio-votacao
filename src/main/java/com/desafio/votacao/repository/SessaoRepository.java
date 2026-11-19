package com.desafio.votacao.repository;

import com.desafio.votacao.model.Sessao;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface SessaoRepository extends JpaRepository<Sessao, UUID> {
    Optional<Sessao> findByPautaPautaId(UUID pautaId);
}
