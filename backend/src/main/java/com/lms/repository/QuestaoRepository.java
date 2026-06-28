package com.lms.repository;

import com.lms.model.Questao;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QuestaoRepository extends JpaRepository<Questao, Long> {
    List<Questao> findByDisciplinaId(Long disciplinaId);

    @org.springframework.data.jpa.repository.Query(
        "select distinct q from Questao q left join q.tags t " +
        "where (:disciplinaId is null or q.disciplina.id = :disciplinaId) " +
        "and (:tagId is null or t.id = :tagId)")
    List<Questao> buscar(Long disciplinaId, Long tagId);

    long countByTagsId(Long tagId);
}
