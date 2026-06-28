package com.lms.repository;

import com.lms.model.Material;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MaterialRepository extends JpaRepository<Material, Long> {
    @org.springframework.data.jpa.repository.Query(
        "select distinct m from Material m join m.tags t where t.id = :tagId")
    List<Material> findByTagId(Long tagId);

    @org.springframework.data.jpa.repository.Query(
        "select distinct m from Material m left join m.tags t " +
        "where (:disciplinaId is null or m.disciplina.id = :disciplinaId) " +
        "and (:tagId is null or t.id = :tagId)")
    List<Material> buscar(Long disciplinaId, Long tagId);

    List<Material> findByDisciplinaProfessorId(Long professorId);

    List<Material> findByDisciplinaIdIn(List<Long> disciplinaIds);
}
