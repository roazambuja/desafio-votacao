package com.desafio.votacao.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Entity
@Table(name = "pautas")
@Getter
@Setter
@NoArgsConstructor
public class Pauta {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID pautaId;

    @Column(nullable = false)
    private String titulo;

    public Pauta(String titulo) {
        this.titulo = titulo;
    }
}
