package com.lms.dto;

import jakarta.validation.constraints.NotBlank;

public class TagDtos {
    public record TagRequest(@NotBlank(message = "Nome da tag é obrigatório") String nome) {}
    public record TagResponse(Long id, String nome, long questoesAssociadas) {}
}
