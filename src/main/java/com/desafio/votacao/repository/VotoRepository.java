package com.desafio.votacao.repository;

import com.desafio.votacao.model.Voto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface VotoRepository extends JpaRepository<Voto, UUID> {
}
