package com.lms.repository;

import com.lms.model.Submissao;
import com.lms.model.SubmissaoStatus;
import com.lms.model.TipoAtividade;
import com.lms.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SubmissaoRepository extends JpaRepository<Submissao, Long> {
    List<Submissao> findByAlunoAndTipoAndAtividadeIdOrderByIdDesc(User aluno, TipoAtividade tipo, Long atividadeId);
    List<Submissao> findByAlunoOrderByDataInicioDesc(User aluno);
    List<Submissao> findByAlunoAndTipo(User aluno, TipoAtividade tipo);
    List<Submissao> findByStatus(SubmissaoStatus status);
}
