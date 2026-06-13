package com.lms.repository;

import com.lms.model.Simulado;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SimuladoRepository extends JpaRepository<Simulado, Long> {

    @org.springframework.data.jpa.repository.Query(
        "select distinct s from Simulado s join s.disciplinas d where d.id = :disciplinaId")
    List<Simulado> findByDisciplinaId(Long disciplinaId);

    @org.springframework.data.jpa.repository.Query(
        "select distinct s from Simulado s join s.disciplinas d where d.id in :disciplinaIds")
    List<Simulado> findByDisciplinaIdIn(List<Long> disciplinaIds);

    List<Simulado> findByCriadoPorId(Long professorId);
}
