package com.lms.repository;

import com.lms.model.Notificacao;
import com.lms.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface NotificacaoRepository extends JpaRepository<Notificacao, Long> {
    List<Notificacao> findByUsuarioOrderByCriadaEmDesc(User usuario);
}
