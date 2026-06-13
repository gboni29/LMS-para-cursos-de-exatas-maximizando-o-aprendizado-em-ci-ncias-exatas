package com.lms.repository;

import com.lms.model.Submissao;
import com.lms.model.SubmissaoStatus;
import com.lms.model.TipoAtividade;
import com.lms.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface SubmissaoRepository extends JpaRepository<Submissao, Long> {
    Optional<Submissao> findByAlunoAndTipoAndAtividadeId(User aluno, TipoAtividade tipo, Long atividadeId);
    List<Submissao> findByAlunoOrderByDataInicioDesc(User aluno);
    List<Submissao> findByAlunoAndTipo(User aluno, TipoAtividade tipo);
    List<Submissao> findByStatus(SubmissaoStatus status);
}
