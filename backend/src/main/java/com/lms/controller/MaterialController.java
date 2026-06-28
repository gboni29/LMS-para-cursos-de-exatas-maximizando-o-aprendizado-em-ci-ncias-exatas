package com.lms.controller;

import com.lms.dto.MaterialDtos.*;
import com.lms.model.*;
import com.lms.repository.*;
import com.lms.security.AppUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.net.URI;
import java.nio.file.*;
import java.util.*;

@RestController
@RequestMapping("/api/materiais")
@RequiredArgsConstructor
public class MaterialController {
    private static final long MAX_PDF_SIZE = 20L * 1024 * 1024;

    private final MaterialRepository materialRepository;
    private final DisciplinaRepository disciplinaRepository;
    private final MatriculaRepository matriculaRepository;
    private final TagRepository tagRepository;

    @Value("${app.upload-dir:./data/uploads}")
    private String uploadDir;

    @GetMapping
    public List<MaterialResponse> listar(@RequestParam(required = false) Long disciplinaId,
                                         @RequestParam(required = false) Long tagId,
                                         @AuthenticationPrincipal AppUserDetails principal) {
        User user = principal.getUser();
        List<Material> permitidos;
        if (user.getRole() == Role.PROFESSOR) {
            permitidos = materialRepository.findByDisciplinaProfessorId(user.getId());
        } else {
            List<Long> ids = matriculaRepository.findByAluno(user).stream()
                    .map(m -> m.getDisciplina().getId()).toList();
            permitidos = ids.isEmpty() ? List.of() : materialRepository.findByDisciplinaIdIn(ids);
        }
        return permitidos.stream()
                .filter(m -> disciplinaId == null || m.getDisciplina().getId().equals(disciplinaId))
                .filter(m -> tagId == null || m.getTags().stream().anyMatch(t -> t.getId().equals(tagId)))
                .map(this::toResponse).toList();
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('PROFESSOR')")
    public MaterialResponse criar(@RequestParam String titulo,
                                    @RequestParam(required = false, defaultValue = "") String descricao,
                                    @RequestParam Long disciplinaId,
                                    @RequestParam List<Long> tagIds,
                                    @RequestParam TipoMaterial tipo,
                                    @RequestParam(required = false) String url,
                                    @RequestPart(required = false) MultipartFile arquivo,
                                    @AuthenticationPrincipal AppUserDetails principal) throws Exception {
        if (!StringUtils.hasText(titulo)) throw new IllegalArgumentException("Título é obrigatório");
        if (tagIds == null || tagIds.isEmpty()) throw new IllegalArgumentException("Selecione ao menos uma tag");
        Disciplina disciplina = disciplinaRepository.findById(disciplinaId)
                .orElseThrow(() -> new NoSuchElementException("Disciplina não encontrada"));
        if (!disciplina.getProfessor().getId().equals(principal.getUser().getId()))
            throw new AccessDeniedException("Disciplina não pertence ao professor logado");

        Material material = new Material();
        material.setTitulo(titulo.trim());
        material.setDescricao(descricao);
        material.setDisciplina(disciplina);
        material.setTipo(tipo);
        material.setTags(new HashSet<>(tagRepository.findAllById(tagIds)));
        if (material.getTags().size() != new HashSet<>(tagIds).size())
            throw new IllegalArgumentException("Uma ou mais tags são inválidas");

        if (tipo == TipoMaterial.PDF) {
            validarPdf(arquivo);
            Path base = Paths.get(uploadDir).toAbsolutePath().normalize();
            Files.createDirectories(base);
            String safeName = UUID.randomUUID() + ".pdf";
            Path destino = base.resolve(safeName).normalize();
            if (!destino.startsWith(base)) throw new IllegalArgumentException("Nome de arquivo inválido");
            arquivo.transferTo(destino);
            material.setArquivoNome(StringUtils.cleanPath(Objects.requireNonNullElse(arquivo.getOriginalFilename(), "material.pdf")));
            material.setArquivoPath(destino.toString());
            material.setUrl("");
        } else {
            validarUrl(url, tipo);
            material.setUrl(url.trim());
        }
        return toResponse(materialRepository.save(material));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('PROFESSOR')")
    public ResponseEntity<Void> excluir(@PathVariable Long id, @AuthenticationPrincipal AppUserDetails principal) throws Exception {
        Material material = buscarComAcesso(id, principal.getUser());
        if (material.getArquivoPath() != null) Files.deleteIfExists(Paths.get(material.getArquivoPath()));
        materialRepository.delete(material);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/arquivo")
    public ResponseEntity<Resource> arquivo(@PathVariable Long id, @AuthenticationPrincipal AppUserDetails principal) throws Exception {
        Material material = buscarComAcesso(id, principal.getUser());
        if (material.getTipo() != TipoMaterial.PDF || material.getArquivoPath() == null)
            throw new NoSuchElementException("PDF não encontrado");
        Resource resource = new UrlResource(Paths.get(material.getArquivoPath()).toUri());
        if (!resource.exists()) throw new NoSuchElementException("Arquivo não encontrado");
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + material.getArquivoNome().replace("\"", "") + "\"")
                .body(resource);
    }

    private Material buscarComAcesso(Long id, User user) {
        Material material = materialRepository.findById(id).orElseThrow(() -> new NoSuchElementException("Material não encontrado"));
        boolean permitido = user.getRole() == Role.PROFESSOR
                ? material.getDisciplina().getProfessor().getId().equals(user.getId())
                : matriculaRepository.existsByAlunoAndDisciplina(user, material.getDisciplina());
        if (!permitido) throw new AccessDeniedException("Acesso negado ao material");
        return material;
    }

    private void validarPdf(MultipartFile arquivo) {
        if (arquivo == null || arquivo.isEmpty()) throw new IllegalArgumentException("Selecione um arquivo PDF");
        if (arquivo.getSize() > MAX_PDF_SIZE) throw new IllegalArgumentException("O PDF deve ter no máximo 20 MB");
        String nome = Objects.requireNonNullElse(arquivo.getOriginalFilename(), "").toLowerCase();
        if (!nome.endsWith(".pdf") || !MediaType.APPLICATION_PDF_VALUE.equalsIgnoreCase(arquivo.getContentType()))
            throw new IllegalArgumentException("Apenas arquivos PDF são permitidos");
    }

    private void validarUrl(String url, TipoMaterial tipo) {
        if (!StringUtils.hasText(url)) throw new IllegalArgumentException("URL é obrigatória");
        try {
            URI uri = URI.create(url.trim());
            if (!("http".equalsIgnoreCase(uri.getScheme()) || "https".equalsIgnoreCase(uri.getScheme()))) throw new Exception();
        } catch (Exception e) {
            throw new IllegalArgumentException("Informe uma URL HTTP ou HTTPS válida");
        }
        if (tipo == TipoMaterial.VIDEO && !(url.contains("youtube.com/embed/") || url.contains("player.vimeo.com/video/")))
            throw new IllegalArgumentException("Use uma URL de embed do YouTube ou Vimeo");
    }

    private MaterialResponse toResponse(Material m) {
        TipoMaterial tipo = m.getTipo() != null ? m.getTipo() : inferirTipo(m.getUrl());
        String url = tipo == TipoMaterial.PDF && m.getArquivoPath() != null ? "/materiais/" + m.getId() + "/arquivo" : m.getUrl();
        return new MaterialResponse(m.getId(), m.getTitulo(), m.getDescricao(), url, tipo, m.getArquivoNome(),
                m.getDisciplina().getId(), m.getDisciplina().getNome(),
                m.getTags().stream().map(t -> new TagResumo(t.getId(), t.getNome())).toList());
    }

    private TipoMaterial inferirTipo(String url) {
        if (url != null && (url.contains("/embed/") || url.contains("player.vimeo"))) return TipoMaterial.VIDEO;
        if (url != null && url.toLowerCase().endsWith(".pdf")) return TipoMaterial.PDF;
        return TipoMaterial.LINK;
    }
}
