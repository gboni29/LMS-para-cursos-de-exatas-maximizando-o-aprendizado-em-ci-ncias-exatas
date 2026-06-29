package com.lms.submissoes.repository;

import com.lms.submissoes.model.RespostaItem;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface RespostaItemRepository extends JpaRepository<RespostaItem, Long> {
    Optional<RespostaItem> findBySubmissaoIdAndQuestaoId(Long submissaoId, Long questaoId);
}
