package com.lms.repository;

import com.lms.model.Disciplina;
import com.lms.model.Matricula;
import com.lms.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MatriculaRepository extends JpaRepository<Matricula, Long> {
    List<Matricula> findByAluno(User aluno);
    Optional<Matricula> findByAlunoAndDisciplina(User aluno, Disciplina disciplina);
    boolean existsByAlunoAndDisciplina(User aluno, Disciplina disciplina);
}
