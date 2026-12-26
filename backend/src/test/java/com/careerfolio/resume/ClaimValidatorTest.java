package com.careerfolio.resume;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ClaimValidatorTest {
    @Test
    void supportedWhenSourcesAreAllowed() {
        Map<String, Object> content = Map.of("sections", List.of(Map.of(
                "items", List.of(Map.of("title", "Engineer", "sourceRecordIds", List.of("emp_1"), "bullets", List.of("Shipped"))))));
        var claims = ClaimValidator.validate(content, Set.of("emp_1"));
        assertEquals("supported", claims.get(0).get("status"));
        assertFalse(ClaimValidator.hasUnsupported(claims));
    }

    @Test
    void unsupportedWhenSourceIsUnknown() {
        Map<String, Object> content = Map.of("sections", List.of(Map.of(
                "items", List.of(Map.of("title", "Invented", "sourceRecordIds", List.of("missing"), "bullets", List.of())))));
        var claims = ClaimValidator.validate(content, Set.of("emp_1"));
        assertEquals("unsupported", claims.get(0).get("status"));
        assertTrue(ClaimValidator.hasUnsupported(claims));
    }
}
