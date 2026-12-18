
package br.com.techx.aula_sb.service;

import br.com.techx.aula_sb.dto.AlunoRequest;
import br.com.techx.aula_sb.dto.AlunoResponse;
import br.com.techx.aula_sb.model.Aluno;
import br.com.techx.aula_sb.repository.AlunoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import br.com.techx.aula_sb.exception.AlunoNotFoundException;

@Service
public class AlunoService {

    @Autowired
    private AlunoRepository alunoRepository;


    public Page<AlunoResponse> findAll(
            String nome,
            Integer minAge,
            Integer maxAge,
            Pageable pageable) {

        Page<Aluno> alunos = alunoRepository.buscarComFiltros(
                nome == null ? "" : nome,
                minAge,
                maxAge,
                pageable
        );

        return alunos.map(this::toResponse);
    }

    public AlunoResponse create(AlunoRequest request) {
        Aluno aluno = new Aluno();
        aluno.setNome(request.getNome());
        aluno.setIdade(request.getIdade());
        aluno.setRa(request.getRa());

        Aluno salvo = alunoRepository.save(aluno);
        return toResponse(salvo);
    }

    public AlunoResponse findById(Long id) {
        Aluno aluno = alunoRepository.findById(id)
                .orElseThrow(() -> new AlunoNotFoundException("Aluno não encontrado"));

        return toResponse(aluno);
    }

    public void update(Long id, AlunoRequest request) {
        Aluno aluno = alunoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Aluno não encontrado"));

        aluno.setNome(request.getNome());
        aluno.setIdade(request.getIdade());
        aluno.setRa(request.getRa());

        alunoRepository.save(aluno);
    }

    public void deleteById(Long id) {
        if (!alunoRepository.existsById(id)) {
            throw new RuntimeException("Aluno não encontrado");
        }

        alunoRepository.deleteById(id);
    }

    private AlunoResponse toResponse(Aluno aluno) {
        return new AlunoResponse(
                aluno.getId(),
                aluno.getNome(),
                aluno.getIdade(),
                aluno.getRa()
        );
    }
}
