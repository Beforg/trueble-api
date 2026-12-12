package unipampa.trueble.api.dto;

import unipampa.trueble.api.domain.AlunoLista;

import java.time.LocalDateTime;
import java.util.UUID;

public record AlunoListaFinalizadaResponseDTO(
        UUID alunoListaId,
        UUID listaId,
        String tituloLista,
        String descricaoLista,
        String nomeProfessor,
        Integer totalQuestoes,
        LocalDateTime iniciadoEm,
        LocalDateTime finalizadoEm
) {
    public AlunoListaFinalizadaResponseDTO(AlunoLista alunoLista, Integer totalQuestoes) {
        this(
                alunoLista.getId(),
                alunoLista.getLista().getId(),
                alunoLista.getLista().getTitulo(),
                alunoLista.getLista().getDescricao(),
                alunoLista.getLista().getProfessor().getNome(),
                totalQuestoes,
                alunoLista.getIniciadoEm(),
                alunoLista.getFinalizadoEm()
        );
    }
}
