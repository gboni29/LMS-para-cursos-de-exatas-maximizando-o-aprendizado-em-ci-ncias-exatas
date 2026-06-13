package com.lms.repository;

import com.lms.model.Questionario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QuestionarioRepository extends JpaRepository<Questionario, Long> {
    List<Questionario> findByDisciplinaId(Long disciplinaId);
    List<Questionario> findByDisciplinaIdIn(List<Long> disciplinaIds);
}
