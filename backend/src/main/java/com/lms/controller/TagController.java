package com.lms.controller;

import com.lms.dto.TagDtos.TagRequest;
import com.lms.dto.TagDtos.TagResponse;
import com.lms.model.Tag;
import com.lms.repository.MaterialRepository;
import com.lms.repository.QuestaoRepository;
import com.lms.repository.TagRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.NoSuchElementException;

/** US-04: CRUD de tags de conteúdo e regra de exclusão para tags em uso. */
@RestController
@RequestMapping("/api/tags")
@RequiredArgsConstructor
public class TagController {

    private final TagRepository tagRepository;
    private final QuestaoRepository questaoRepository;
    private final MaterialRepository materialRepository;

    @GetMapping
    public List<TagResponse> listar() {
        return tagRepository.findAll().stream()
                .map(t -> new TagResponse(t.getId(), t.getNome(), questaoRepository.countByTagsId(t.getId())))
                .toList();
    }

    @PostMapping
    @PreAuthorize("hasRole('PROFESSOR')")
    public TagResponse criar(@Valid @RequestBody TagRequest req) {
        if (tagRepository.findByNomeIgnoreCase(req.nome()).isPresent()) {
            throw new IllegalArgumentException("Já existe uma tag com este nome");
        }
        Tag tag = new Tag();
        tag.setNome(req.nome());
        tagRepository.save(tag);
        return new TagResponse(tag.getId(), tag.getNome(), 0);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('PROFESSOR')")
    public TagResponse editar(@PathVariable Long id, @Valid @RequestBody TagRequest req) {
        Tag tag = tagRepository.findById(id).orElseThrow(() -> new NoSuchElementException("Tag não encontrada"));
        tagRepository.findByNomeIgnoreCase(req.nome()).filter(t -> !t.getId().equals(id)).ifPresent(t -> {
            throw new IllegalArgumentException("Já existe uma tag com este nome");
        });
        tag.setNome(req.nome());
        tagRepository.save(tag);
        return new TagResponse(tag.getId(), tag.getNome(), questaoRepository.countByTagsId(id));
    }

    // Exclusão de tag em uso exige confirmação explícita via parâmetro "force"
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('PROFESSOR')")
    public ResponseEntity<?> excluir(@PathVariable Long id, @RequestParam(defaultValue = "false") boolean force) {
        Tag tag = tagRepository.findById(id).orElseThrow(() -> new NoSuchElementException("Tag não encontrada"));
        long emUso = questaoRepository.countByTagsId(id);
        if (emUso > 0 && !force) {
            return ResponseEntity.status(409).body(java.util.Map.of(
                    "message", "Esta tag está associada a " + emUso + " questão(ões). Confirme a exclusão para continuar.",
                    "questoesAssociadas", emUso,
                    "confirmacaoNecessaria", true
            ));
        }

        questaoRepository.buscar(null, id).forEach(q -> {
            q.getTags().removeIf(t -> t.getId().equals(id));
            questaoRepository.save(q);
        });
        materialRepository.findByTagId(id).forEach(m -> {
            m.getTags().removeIf(t -> t.getId().equals(id));
            materialRepository.save(m);
        });
        tagRepository.delete(tag);
        return ResponseEntity.noContent().build();
    }
}
