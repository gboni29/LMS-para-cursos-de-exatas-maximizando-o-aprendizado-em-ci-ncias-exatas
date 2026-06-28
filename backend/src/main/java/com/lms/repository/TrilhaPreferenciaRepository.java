package com.lms.repository;
import com.lms.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface TrilhaPreferenciaRepository extends JpaRepository<TrilhaPreferencia, Long> {
    List<TrilhaPreferencia> findByAluno(User aluno);
    Optional<TrilhaPreferencia> findByAlunoAndTag(User aluno, Tag tag);
}
