package com.lms.repository;

import com.lms.model.Disciplina;
import com.lms.model.DisciplinaStatus;
import com.lms.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DisciplinaRepository extends JpaRepository<Disciplina, Long> {
    List<Disciplina> findByProfessor(User professor);
    boolean existsByCodigo(String codigo);

    @org.springframework.data.jpa.repository.Query(
        "select d from Disciplina d join Matricula m on m.disciplina = d " +
        "where m.aluno = :aluno and d.status = :status")
    List<Disciplina> findDisciplinasMatriculadas(User aluno, DisciplinaStatus status);
}
