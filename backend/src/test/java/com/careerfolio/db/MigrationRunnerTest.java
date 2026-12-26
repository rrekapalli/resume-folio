package com.careerfolio.db;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MigrationRunnerTest {
    @Test
    void refusesDestructiveSql() {
        assertTrue(MigrationRunner.isDestructive("DROP TABLE account"));
        assertFalse(MigrationRunner.isDestructive("CREATE TABLE account (id TEXT)"));
        assertTrue(MigrationRunner.isBaseline("000_baseline.sql"));
    }
}
