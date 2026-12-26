package com.careerfolio.resume;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFRun;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class ResumeRenderer {
    private ResumeRenderer() {}

    public static List<String> lines(Map<String, Object> content) {
        List<String> out = new ArrayList<>();
        Map<String, Object> contact = map(content.get("contact"));
        add(out, str(contact.get("fullName")));
        String meta = join(" | ", str(contact.get("email")), str(contact.get("phone")), str(contact.get("location")));
        add(out, meta);
        add(out, str(contact.get("headline")));
        out.add("");
        for (Object sectionObj : list(content.get("sections"))) {
            Map<String, Object> section = map(sectionObj);
            if (Boolean.TRUE.equals(section.get("excluded"))) {
                continue;
            }
            add(out, str(section.get("heading")).toUpperCase());
            for (Object itemObj : list(section.get("items"))) {
                Map<String, Object> item = map(itemObj);
                add(out, str(item.get("title")));
                add(out, str(item.get("subtitle")));
                for (Object bullet : list(item.get("bullets"))) {
                    add(out, "• " + String.valueOf(bullet));
                }
                if (item.get("text") != null && !str(item.get("text")).isBlank()) {
                    add(out, str(item.get("text")));
                }
            }
            out.add("");
        }
        return out;
    }

    public static byte[] pdf(Map<String, Object> content) throws IOException {
        try (PDDocument doc = new PDDocument(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            PDType1Font font = new PDType1Font(Standard14Fonts.FontName.HELVETICA);
            PDType1Font bold = new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD);
            PDPage page = new PDPage(PDRectangle.LETTER);
            doc.addPage(page);
            PDPageContentStream cs = new PDPageContentStream(doc, page);
            float y = 740;
            cs.beginText();
            cs.setFont(bold, 14);
            cs.newLineAtOffset(54, y);
            boolean first = true;
            for (String line : lines(content)) {
                if (!first) {
                    cs.newLineAtOffset(0, -14);
                    y -= 14;
                }
                first = false;
                if (y < 54) {
                    cs.endText();
                    cs.close();
                    page = new PDPage(PDRectangle.LETTER);
                    doc.addPage(page);
                    cs = new PDPageContentStream(doc, page);
                    y = 740;
                    cs.beginText();
                    cs.newLineAtOffset(54, y);
                }
                boolean heading = !line.isBlank() && line.equals(line.toUpperCase()) && line.length() < 40 && !line.startsWith("•");
                cs.setFont(heading ? bold : font, heading ? 11 : 10);
                cs.showText(sanitize(line.isBlank() ? " " : line));
            }
            cs.endText();
            cs.close();
            doc.save(out);
            return out.toByteArray();
        }
    }

    public static byte[] docx(Map<String, Object> content) throws IOException {
        try (XWPFDocument doc = new XWPFDocument(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            for (String line : lines(content)) {
                XWPFParagraph p = doc.createParagraph();
                XWPFRun run = p.createRun();
                boolean heading = !line.isBlank() && line.equals(line.toUpperCase()) && line.length() < 40 && !line.startsWith("•");
                run.setBold(heading);
                run.setFontFamily("Calibri");
                run.setFontSize(heading ? 12 : 11);
                run.setText(line);
            }
            doc.write(out);
            return out.toByteArray();
        }
    }

    public static String html(Map<String, Object> content, String templateId) {
        StringBuilder sb = new StringBuilder();
        sb.append("<article class=\"resume ").append(escape(templateId)).append("\">");
        for (String line : lines(content)) {
            if (line.isBlank()) {
                sb.append("<div class=\"gap\"></div>");
            } else if (line.equals(line.toUpperCase()) && line.length() < 40 && !line.startsWith("•")) {
                sb.append("<h2>").append(escape(line)).append("</h2>");
            } else {
                sb.append("<p>").append(escape(line)).append("</p>");
            }
        }
        sb.append("</article>");
        return sb.toString();
    }

    private static void add(List<String> out, String value) {
        if (value != null && !value.isBlank()) {
            out.add(value);
        }
    }

    private static String join(String sep, String... parts) {
        StringBuilder sb = new StringBuilder();
        for (String part : parts) {
            if (part == null || part.isBlank()) continue;
            if (!sb.isEmpty()) sb.append(sep);
            sb.append(part);
        }
        return sb.toString();
    }

    private static String sanitize(String value) {
        StringBuilder sb = new StringBuilder();
        for (char c : value.toCharArray()) {
            sb.append(c < 32 || c > 126 ? '?' : c);
        }
        return sb.toString();
    }

    private static String escape(String value) {
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    @SuppressWarnings("unchecked")
    static Map<String, Object> map(Object value) {
        return value instanceof Map<?, ?> m ? (Map<String, Object>) m : Map.of();
    }

    @SuppressWarnings("unchecked")
    static List<Object> list(Object value) {
        return value instanceof List<?> l ? (List<Object>) l : List.of();
    }

    static String str(Object value) {
        return value == null ? "" : String.valueOf(value);
    }
}
