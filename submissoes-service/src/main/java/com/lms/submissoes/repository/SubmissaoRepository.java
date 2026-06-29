package com.lms.submissoes.repository;

import com.lms.submissoes.model.Submissao;
import com.lms.submissoes.model.TipoAtividade;
import com.lms.submissoes.model.StatusSubmissao;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface SubmissaoRepository extends JpaRepository<Submissao, Long> {
    Optional<Submissao> findFirstByAlunoIdAndAtividadeIdAndTipoAtividadeOrderByIdDesc(
        Long alunoId, Long atividadeId, TipoAtividade tipoAtividade);
    List<Submissao> findByAlunoIdOrderByDataInicioDesc(Long alunoId);
    List<Submissao> findByStatusOrderByDataFinalizacaoDesc(StatusSubmissao status);
}
