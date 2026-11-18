package com.desafio.votacao.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "sessoes")
@Getter
@Setter
@NoArgsConstructor
public class Sessao {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID sessaoId;

    @OneToOne(optional = false)
    @JoinColumn(name = "pauta_id", nullable = false, unique = true)
    private Pauta pauta;

    @Column(nullable = false)
    private Instant abertura;

    @Column(nullable = false)
    private Instant fechamento;

    public Sessao(Pauta pauta, Instant abertura, Instant fechamento) {
        this.pauta = pauta;
        this.abertura = abertura;
        this.fechamento = fechamento;
    }
}
