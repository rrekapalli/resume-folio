package com.careerfolio.resume;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertTrue;

class ResumeRendererTest {
    @Test
    void pdfKeepsSelectableReadingOrder() throws Exception {
        Map<String, Object> content = Map.of(
                "contact", Map.of("fullName", "Ada Lovelace", "email", "ada@example.com", "headline", "Engineer"),
                "sections", List.of(Map.of(
                        "heading", "Experience",
                        "items", List.of(Map.of("title", "Analyst", "bullets", List.of("Wrote notes"), "sourceRecordIds", List.of("emp_1"))))));
        byte[] pdf = ResumeRenderer.pdf(content);
        try (PDDocument doc = Loader.loadPDF(pdf)) {
            String text = new PDFTextStripper().getText(doc);
            assertTrue(text.contains("Ada Lovelace"));
            assertTrue(text.indexOf("Ada Lovelace") < text.indexOf("EXPERIENCE"));
            assertTrue(text.contains("Wrote notes"));
        }
    }
}
