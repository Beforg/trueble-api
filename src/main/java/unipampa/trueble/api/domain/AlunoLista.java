package unipampa.trueble.api.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import unipampa.trueble.api.enums.StatusLista;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Entity
@Table(name = "alunos_listas")
@AllArgsConstructor
@NoArgsConstructor
public class AlunoLista {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne
    @JoinColumn(name = "aluno_id", nullable = false)
    private Aluno aluno;

    @ManyToOne
    @JoinColumn(name = "lista_id", nullable = false)
    private ListaDeQuestoes lista;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusLista status = StatusLista.PENDENTE;

    @Column(name = "iniciado_em")
    private LocalDateTime iniciadoEm = LocalDateTime.now();

    @Column(name = "finalizado_em")
    private LocalDateTime finalizadoEm;
}
