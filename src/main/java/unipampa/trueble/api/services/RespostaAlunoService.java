package unipampa.trueble.api.services;

import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import unipampa.trueble.api.domain.Aluno;
import unipampa.trueble.api.domain.AlunoLista;
import unipampa.trueble.api.domain.ListaDeQuestoes;
import unipampa.trueble.api.domain.Questao;
import unipampa.trueble.api.domain.RespostaAluno;
import unipampa.trueble.api.dto.AlunoListaFinalizadaResponseDTO;
import unipampa.trueble.api.dto.RespostaAlunoRequestDTO;
import unipampa.trueble.api.dto.RespostaAlunoResponseDTO;
import unipampa.trueble.api.enums.StatusLista;
import unipampa.trueble.api.repository.AlunoListaRepository;
import unipampa.trueble.api.repository.AlunoTurmaRepository;
import unipampa.trueble.api.repository.ListaDeQuestoesRepository;
import unipampa.trueble.api.repository.ListaQuestaoRepository;
import unipampa.trueble.api.repository.QuestaoRepository;
import unipampa.trueble.api.repository.RespostaAlunoRepository;
import unipampa.trueble.api.repository.UsuarioRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class RespostaAlunoService {

    private final RespostaAlunoRepository respostaAlunoRepository;
    private final UsuarioRepository usuarioRepository;
    private final ListaDeQuestoesRepository listaDeQuestoesRepository;
    private final ListaQuestaoRepository listaQuestaoRepository;
    private final QuestaoRepository questaoRepository;
    private final AlunoTurmaRepository alunoTurmaRepository;
    private final AlunoListaRepository alunoListaRepository;

    public RespostaAlunoService(RespostaAlunoRepository respostaAlunoRepository,
                                UsuarioRepository usuarioRepository,
                                ListaDeQuestoesRepository listaDeQuestoesRepository,
                                ListaQuestaoRepository listaQuestaoRepository,
                                QuestaoRepository questaoRepository,
                                AlunoTurmaRepository alunoTurmaRepository,
                                AlunoListaRepository alunoListaRepository) {
        this.respostaAlunoRepository = respostaAlunoRepository;
        this.usuarioRepository = usuarioRepository;
        this.listaDeQuestoesRepository = listaDeQuestoesRepository;
        this.listaQuestaoRepository = listaQuestaoRepository;
        this.questaoRepository = questaoRepository;
        this.alunoTurmaRepository = alunoTurmaRepository;
        this.alunoListaRepository = alunoListaRepository;
    }

    @Transactional
    public RespostaAlunoResponseDTO criarResposta(Jwt jwt, UUID listaId, RespostaAlunoRequestDTO dto) {
        UUID alunoId = UUID.fromString(jwt.getSubject());
        var usuario = usuarioRepository.findById(alunoId)
                .orElseThrow(() -> new RuntimeException("Aluno não encontrado"));
        if (!(usuario instanceof Aluno aluno)) {
            throw new RuntimeException("Usuário autenticado não é um aluno");
        }
        ListaDeQuestoes lista = listaDeQuestoesRepository.findById(listaId)
                .orElseThrow(() -> new RuntimeException("Lista de questões não encontrada"));

        if (!alunoTurmaRepository.existsByAlunoIdAndTurmaId(alunoId, lista.getTurma().getId())) {
            throw new RuntimeException("Aluno não pertence à turma da lista");
        }
        if (!listaQuestaoRepository.existsByListaIdAndQuestaoId(listaId, dto.questaoId())) {
            throw new RuntimeException("Questão não pertence à lista");
        }

        Questao questao = questaoRepository.findById(dto.questaoId())
                .orElseThrow(() -> new RuntimeException("Questão não encontrada"));

        RespostaAluno respostaAluno = new RespostaAluno();
        respostaAluno.setAluno(aluno);
        respostaAluno.setLista(lista);
        respostaAluno.setQuestao(questao);
        respostaAluno.setResposta(dto.resposta());
        respostaAluno.setCorreta(dto.correta());
        respostaAluno.setRespondidaEm(LocalDateTime.now());

        alunoListaRepository.findByAlunoIdAndListaId(alunoId, listaId)
                .orElseGet(() -> {
                    AlunoLista alunoLista = new AlunoLista();
                    alunoLista.setAluno(aluno);
                    alunoLista.setLista(lista);
                    return alunoListaRepository.save(alunoLista);
                });

        return new RespostaAlunoResponseDTO(respostaAlunoRepository.save(respostaAluno));
    }

    @Transactional(readOnly = true)
    public List<RespostaAlunoResponseDTO> listarRespostas(Jwt jwt, UUID listaId) {
        UUID alunoId = UUID.fromString(jwt.getSubject());
        return respostaAlunoRepository.findByAlunoIdAndListaId(alunoId, listaId)
                .stream()
                .map(RespostaAlunoResponseDTO::new)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AlunoListaFinalizadaResponseDTO> listarFinalizadas(Jwt jwt) {
        UUID alunoId = UUID.fromString(jwt.getSubject());
        return alunoListaRepository.findByAlunoIdAndStatus(alunoId, StatusLista.FINALIZADO)
                .stream()
                .map(al -> new AlunoListaFinalizadaResponseDTO(
                        al,
                        listaQuestaoRepository.countByListaId(al.getLista().getId())
                ))
                .toList();
    }

    @Transactional
    public void finalizarLista(Jwt jwt, UUID listaId) {
        UUID alunoId = UUID.fromString(jwt.getSubject());
        var usuario = usuarioRepository.findById(alunoId)
                .orElseThrow(() -> new RuntimeException("Aluno não encontrado"));
        if (!(usuario instanceof Aluno)) {
            throw new RuntimeException("Usuário autenticado não é um aluno");
        }

        AlunoLista alunoLista = alunoListaRepository.findByAlunoIdAndListaId(alunoId, listaId)
                .orElseThrow(() -> new RuntimeException("Lista não iniciada pelo aluno"));

        if (alunoLista.getStatus() == StatusLista.FINALIZADO) {
            throw new RuntimeException("Lista já finalizada");
        }

        alunoLista.setStatus(StatusLista.FINALIZADO);
        alunoLista.setFinalizadoEm(LocalDateTime.now());
    }
}
