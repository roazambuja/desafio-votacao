package com.desafio.votacao.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Entity
@Table(name = "votos", uniqueConstraints = @UniqueConstraint(columnNames = {"pauta_id", "associado_id"}))
@Getter
@Setter
@NoArgsConstructor
public class Voto {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID votoId;

    @ManyToOne(optional = false)
    @JoinColumn(name = "pauta_id", nullable = false)
    private Pauta pauta;

    @Column(name = "associado_id", nullable = false, length = 11)
    private String associadoId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ValorVoto valor;

    public Voto(Pauta pauta, String associadoId, ValorVoto valor) {
        this.pauta = pauta;
        this.associadoId = associadoId;
        this.valor = valor;
    }
}
