package com.aitest.tests.db;

import com.aitest.base.BaseApiTest;
import com.aitest.db.DatabaseClient;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.util.Map;
import java.util.Optional;

/**
 * Database validation layer — simulates post-API persistence checks against PostgreSQL.
 */
public class UserDbValidationTest extends BaseApiTest {

    private DatabaseClient db;
    private boolean dbAvailable;

    @BeforeClass(alwaysRun = true)
    public void setUpDb() {
        try {
            db = new DatabaseClient();
            db.execute("""
                    CREATE TABLE IF NOT EXISTS app_users (
                        id SERIAL PRIMARY KEY,
                        email VARCHAR(255) UNIQUE NOT NULL,
                        full_name VARCHAR(255) NOT NULL,
                        role VARCHAR(50) NOT NULL,
                        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                    )
                    """);
            db.update("DELETE FROM app_users WHERE email = ?", "demo.qa@aitest.local");
            db.update("""
                    INSERT INTO app_users (email, full_name, role)
                    VALUES (?, ?, ?)
                    """, "demo.qa@aitest.local", "Demo QA", "tester");
            dbAvailable = true;
            step("PostgreSQL ready — seeded demo.qa@aitest.local");
        } catch (Exception e) {
            dbAvailable = false;
            step("PostgreSQL unavailable: " + e.getMessage());
        }
    }

    @AfterClass(alwaysRun = true)
    public void tearDownDb() {
        if (db != null) {
            try {
                db.update("DELETE FROM app_users WHERE email = ?", "demo.qa@aitest.local");
            } catch (Exception ignored) {
                // best-effort cleanup
            }
            db.close();
        }
    }

    private void requireDb() {
        if (!dbAvailable) {
            throw new SkipException("PostgreSQL not running. Start with: docker compose up -d");
        }
    }

    @Test(description = "Seeded user exists in PostgreSQL", groups = {"db", "smoke"})
    public void seededUser_shouldExist() {
        requireDb();
        step("Query app_users by email");
        Optional<Map<String, Object>> row = db.queryOne(
                "SELECT email, full_name, role FROM app_users WHERE email = ?",
                "demo.qa@aitest.local");

        Assert.assertTrue(row.isPresent(), "Expected seeded user row");
        Assert.assertEquals(row.get().get("full_name"), "Demo QA");
        Assert.assertEquals(row.get().get("role"), "tester");
    }

    @Test(description = "User count is at least 1 after seed", groups = {"db"})
    public void userCount_shouldBePositive() {
        requireDb();
        step("COUNT(*) FROM app_users");
        Assert.assertTrue(db.count("app_users") >= 1);
    }

    @Test(description = "Update role and verify persistence", groups = {"db"})
    public void updateRole_shouldPersist() {
        requireDb();
        step("UPDATE role to lead_tester and re-read");
        int updated = db.update(
                "UPDATE app_users SET role = ? WHERE email = ?",
                "lead_tester", "demo.qa@aitest.local");
        Assert.assertEquals(updated, 1);

        String role = (String) db.queryOne(
                "SELECT role FROM app_users WHERE email = ?",
                "demo.qa@aitest.local").orElseThrow().get("role");
        Assert.assertEquals(role, "lead_tester");
    }
}
