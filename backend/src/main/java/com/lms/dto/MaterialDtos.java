package com.lms.dto;

import com.lms.model.TipoMaterial;
import java.util.List;

public class MaterialDtos {
    public record TagResumo(Long id, String nome) {}
    public record MaterialResponse(Long id, String titulo, String descricao, String url, TipoMaterial tipo,
                                   String arquivoNome, Long disciplinaId, String disciplinaNome,
                                   List<TagResumo> tags) {}
}
