package com.lms.controller;

import com.lms.dto.FeedbackDtos.NotificacaoResponse;
import com.lms.model.Notificacao;
import com.lms.repository.NotificacaoRepository;
import com.lms.security.AppUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/notificacoes")
@RequiredArgsConstructor
public class NotificacaoController {
    private final NotificacaoRepository repository;

    @GetMapping
    public List<NotificacaoResponse> listar(@AuthenticationPrincipal AppUserDetails principal) {
        return repository.findByUsuarioOrderByCriadaEmDesc(principal.getUser()).stream()
                .map(n -> new NotificacaoResponse(n.getId(), n.getMensagem(), n.getLinkReferencia(), n.isLida(), n.getCriadaEm())).toList();
    }

    @PutMapping("/{id}/ler")
    public void ler(@PathVariable Long id, @AuthenticationPrincipal AppUserDetails principal) {
        Notificacao n = repository.findById(id).orElseThrow(() -> new NoSuchElementException("Notificação não encontrada"));
        if (!n.getUsuario().getId().equals(principal.getUser().getId())) throw new AccessDeniedException("Acesso negado");
        n.setLida(true);
        repository.save(n);
    }
}
