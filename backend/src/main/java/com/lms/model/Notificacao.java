package com.lms.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "notificacoes")
@Data
@NoArgsConstructor
public class Notificacao {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id")
    private User usuario;
    @Column(nullable = false, length = 500)
    private String mensagem;
    @Column(name = "link_referencia")
    private String linkReferencia;
    @Column(nullable = false)
    private boolean lida;
    @Column(nullable = false)
    private LocalDateTime criadaEm = LocalDateTime.now();
}
