
package br.com.techx.aula_sb.repository;

import br.com.techx.aula_sb.model.Aluno;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface AlunoRepository extends JpaRepository<Aluno, Long> {

    @Query("""
        SELECT a FROM Aluno a
        WHERE (:nome = '' OR LOWER(a.nome) LIKE LOWER(CONCAT('%', :nome, '%')))
        AND (:minAge IS NULL OR a.idade >= :minAge)
        AND (:maxAge IS NULL OR a.idade <= :maxAge)
    """)
    Page<Aluno> buscarComFiltros(
            @Param("nome") String nome,
            @Param("minAge") Integer minAge,
            @Param("maxAge") Integer maxAge,
            Pageable pageable
    );
}
