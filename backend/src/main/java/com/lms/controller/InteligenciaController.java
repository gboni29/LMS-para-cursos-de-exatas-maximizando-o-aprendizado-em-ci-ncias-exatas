package com.lms.controller;

import com.lms.dto.InteligenciaDtos.*;
import com.lms.security.AppUserDetails;
import com.lms.service.InteligenciaService;
import lombok.RequiredArgsConstructor;
import org.apache.pdfbox.pdmodel.*;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.io.ByteArrayOutputStream;

@RestController
@RequestMapping("/api/inteligencia")
@RequiredArgsConstructor
public class InteligenciaController {
    private final InteligenciaService service;

    @GetMapping("/trilha")
    @PreAuthorize("hasRole('ALUNO')")
    public TrilhaResponse trilha(@AuthenticationPrincipal AppUserDetails principal) { return service.trilha(principal.getUser()); }

    @PutMapping("/trilha/{tagId}")
    @PreAuthorize("hasRole('ALUNO')")
    public void status(@PathVariable Long tagId, @RequestBody StatusRequest request,
                       @AuthenticationPrincipal AppUserDetails principal) {
        service.definirStatus(principal.getUser(), tagId, request.status());
    }

    @GetMapping("/relatorio-turma")
    @PreAuthorize("hasRole('PROFESSOR')")
    public RelatorioIaResponse relatorio(@RequestParam(required = false) Long disciplinaId,
                                         @AuthenticationPrincipal AppUserDetails principal) {
        return service.relatorio(principal.getUser(), disciplinaId);
    }

    @GetMapping(value = "/relatorio-turma.pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    @PreAuthorize("hasRole('PROFESSOR')")
    public ResponseEntity<byte[]> pdf(@RequestParam(required = false) Long disciplinaId,
                                      @AuthenticationPrincipal AppUserDetails principal) throws Exception {
        RelatorioIaResponse r = service.relatorio(principal.getUser(), disciplinaId);
        try (PDDocument doc = new PDDocument(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            PDPage page = new PDPage(); doc.addPage(page);
            try (PDPageContentStream cs = new PDPageContentStream(doc, page)) {
                cs.beginText(); cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 16);
                cs.newLineAtOffset(50, 750); cs.showText("Relatorio inteligente de aprendizagem");
                cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 10); cs.setLeading(16);
                cs.newLine(); cs.showText(limpar(r.resumoExecutivo()));
                cs.newLine(); cs.newLine(); cs.showText("Topicos prioritarios:");
                for (Destaque d : r.dificuldades()) {
                    cs.newLine(); cs.showText(limpar("- " + d.topico() + ": " + String.format("%.0f", d.taxaErro()) + "% de erro"));
                }
                cs.endText();
            }
            doc.save(out);
            return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=relatorio-turma.pdf").body(out.toByteArray());
        }
    }

    private String limpar(String valor) { return valor.replaceAll("[^\\x20-\\x7E]", ""); }
}
