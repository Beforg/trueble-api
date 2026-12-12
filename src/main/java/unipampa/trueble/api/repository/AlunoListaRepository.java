package unipampa.trueble.api.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import unipampa.trueble.api.domain.AlunoLista;

import java.util.Optional;
import java.util.UUID;

public interface AlunoListaRepository extends JpaRepository<AlunoLista, UUID> {
    Optional<AlunoLista> findByAlunoIdAndListaId(UUID alunoId, UUID listaId);
}
