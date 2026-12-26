package com.careerfolio.resume;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class ClaimValidator {
    private ClaimValidator() {}

    public static List<Map<String, Object>> validate(Map<String, Object> content, Set<String> allowedIds) {
        List<Map<String, Object>> claims = new ArrayList<>();
        for (Object sectionObj : ResumeRenderer.list(content.get("sections"))) {
            Map<String, Object> section = ResumeRenderer.map(sectionObj);
            for (Object itemObj : ResumeRenderer.list(section.get("items"))) {
                Map<String, Object> item = ResumeRenderer.map(itemObj);
                List<Object> sources = ResumeRenderer.list(item.get("sourceRecordIds"));
                String text = ResumeRenderer.str(item.get("title")) + " " + ResumeRenderer.str(item.get("text"));
                for (Object bullet : ResumeRenderer.list(item.get("bullets"))) {
                    text += " " + bullet;
                }
                if (text.isBlank()) {
                    continue;
                }
                String status;
                if (sources.isEmpty()) {
                    status = "incomplete";
                } else if (sources.stream().allMatch(id -> allowedIds.contains(String.valueOf(id)))) {
                    status = "supported";
                } else {
                    status = "unsupported";
                }
                Map<String, Object> claim = new LinkedHashMap<>();
                claim.put("text", text.trim());
                claim.put("status", status);
                claim.put("sourceRecordIds", sources);
                claims.add(claim);
            }
        }
        return claims;
    }

    public static boolean hasUnsupported(List<Map<String, Object>> claims) {
        return claims.stream().anyMatch(c -> "unsupported".equals(c.get("status")));
    }
}
