package de.hsm.macs26.injectionapp;

import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

import java.util.Map;

@RestController
public class SessionController {

    private final JdbcTemplate postgresLookupJdbcTemplate;
    private final JdbcTemplate mysqlLookupJdbcTemplate;
    private final JdbcTemplate postgresBlindJdbcTemplate;
    private final JdbcTemplate mysqlBlindJdbcTemplate;
    private final VulnerabilityStateService vulnerabilityState;

    public SessionController(
            @Qualifier("postgresLookupJdbcTemplate") JdbcTemplate postgresLookupJdbcTemplate,
            @Qualifier("mysqlLookupJdbcTemplate") JdbcTemplate mysqlLookupJdbcTemplate,
            @Qualifier("postgresBlindJdbcTemplate") JdbcTemplate postgresBlindJdbcTemplate,
            @Qualifier("mysqlBlindJdbcTemplate") JdbcTemplate mysqlBlindJdbcTemplate,
            VulnerabilityStateService vulnerabilityState) {
        this.postgresLookupJdbcTemplate = postgresLookupJdbcTemplate;
        this.mysqlLookupJdbcTemplate = mysqlLookupJdbcTemplate;
        this.postgresBlindJdbcTemplate = postgresBlindJdbcTemplate;
        this.mysqlBlindJdbcTemplate = mysqlBlindJdbcTemplate;
        this.vulnerabilityState = vulnerabilityState;
    }

    @GetMapping("/api/session")
    public ResponseEntity<Map<String, Object>> getSessionInfo(HttpSession session) {
        Object user = session.getAttribute("user");
        Object selectedDb = session.getAttribute("selectedDb");

        if (user == null || selectedDb == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        return ResponseEntity.ok(Map.of(
                "user", user.toString(),
                "selectedDb", selectedDb.toString()
        ));
    }

    @PostMapping("/api/logout")
    public ResponseEntity<Void> logout(HttpSession session) {
        session.invalidate();
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/api/tools/student-search")
    public ResponseEntity<Map<String, Object>> searchStudents(
            @RequestParam("studentId") String studentId,
            HttpSession session) {

        if (!Boolean.TRUE.equals(session.getAttribute("authenticated"))) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Please log in first."));
        }

        Object selectedDb = session.getAttribute("selectedDb");
        if (selectedDb == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "No database is selected."));
        }

        JdbcTemplate targetTemplate;
        if ("postgresql".equalsIgnoreCase(selectedDb.toString())
                || "postgres".equalsIgnoreCase(selectedDb.toString())) {
            targetTemplate = postgresLookupJdbcTemplate;
        } else if ("mysql".equalsIgnoreCase(selectedDb.toString())) {
            targetTemplate = mysqlLookupJdbcTemplate;
        } else {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Unsupported database selection."));
        }

        String input = studentId == null ? "" : studentId.trim();
        if (input.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Enter a student ID or 'all'."));
        }

        try {
            List<Map<String, Object>> rows;

            if ("all".equalsIgnoreCase(input)) {
                String sql =
                        "SELECT id, firstname, lastname FROM students ORDER BY id";
                rows = targetTemplate.queryForList(sql);

            } else if (vulnerabilityState.isActive("student-lookup")) {
                String sql =
                        "SELECT id, firstname, lastname, address " +
                                "FROM students WHERE id = " + input;
                rows = targetTemplate.queryForList(sql);

            } else {
                long id = Long.parseLong(input);
                String sql =
                        "SELECT id, firstname, lastname, address " +
                                "FROM students WHERE id = ?";
                rows = targetTemplate.queryForList(sql, id);
            }

            return ResponseEntity.ok(Map.of(
                    "rows", rows,
                    "count", rows.size()
            ));

        } catch (NumberFormatException ex) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Enter student (numeric) ID or 'all'."));

        } catch (Exception ex) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Could not run this search."));
        }
    }

    // Union injection form control

    @PostMapping("/api/tools/union-search")
    public ResponseEntity<Map<String, Object>> searchProfessor(
            @RequestParam("unionInput") String unionInput,
            HttpSession session) {

        if (!Boolean.TRUE.equals(session.getAttribute("authenticated"))) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Please log in first."));
        }

        Object selectedDb = session.getAttribute("selectedDb");
        if (selectedDb == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "No database is selected."));
        }

        JdbcTemplate targetTemplate;
        if ("postgresql".equalsIgnoreCase(selectedDb.toString())
                || "postgres".equalsIgnoreCase(selectedDb.toString())) {
            targetTemplate = postgresLookupJdbcTemplate;
        } else if ("mysql".equalsIgnoreCase(selectedDb.toString())) {
            targetTemplate = mysqlLookupJdbcTemplate;
        } else {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Unsupported database selection."));
        }

        String input = unionInput == null ? "" : unionInput.trim();
        if (input.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Enter a student ID or 'all'."));
        }

        try {
            List<Map<String, Object>> rows;

            if ("all".equalsIgnoreCase(input)) {
                String sql =
                        "SELECT id, firstname, lastname FROM students ORDER BY id";
                rows = targetTemplate.queryForList(sql);

            } else if (vulnerabilityState.isActive("professor-lookup")) {
                String sql =
                        "SELECT id, firstname, lastname, address " +
                                "FROM students WHERE id = " + input;
                rows = targetTemplate.queryForList(sql);

            } else {
                long id = Long.parseLong(input);
                String sql =
                        "SELECT id, firstname, lastname, address " +
                                "FROM students WHERE id = ?";
                rows = targetTemplate.queryForList(sql, id);
            }

            return ResponseEntity.ok(Map.of(
                    "rows", rows,
                    "count", rows.size()
            ));

        } catch (NumberFormatException ex) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Enter student (numeric) ID or 'all'."));

        } catch (Exception ex) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Could not run this search."));
        }
    }

    // Blind boolean injection control

    @PostMapping("/api/tools/blind-grade-check")
    public ResponseEntity<Map<String, Object>> checkBlindGrade(
            @RequestParam("graduateId") String graduateId,
            HttpSession session) {

        if (!Boolean.TRUE.equals(session.getAttribute("authenticated"))) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Please log in first."));
        }

        Object selectedDb = session.getAttribute("selectedDb");
        if (selectedDb == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "No database is selected."));
        }

        JdbcTemplate targetTemplate;
        if ("postgresql".equalsIgnoreCase(selectedDb.toString())) {
            targetTemplate = postgresBlindJdbcTemplate;
        } else if ("mysql".equalsIgnoreCase(selectedDb.toString())) {
            targetTemplate = mysqlBlindJdbcTemplate;
        } else {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Unsupported database."));
        }

        String input = graduateId == null ? "" : graduateId.trim();
        if (input.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Enter a graduate ID."));
        }

        try {
            List<Map<String, Object>> rows;

            if (vulnerabilityState.isActive("blind-bool")) {
                String sql = "SELECT id FROM graduates WHERE id = " + input;
                rows = targetTemplate.queryForList(sql);
            } else {
                long id = Long.parseLong(input);
                String sql = "SELECT id FROM graduates WHERE id = ?";
                rows = targetTemplate.queryForList(sql, id);
            }

            boolean matched = !rows.isEmpty();
            return ResponseEntity.ok(Map.of(
                    "matched", matched,
                    "message", matched ? "Condition matched." : "No match."
            ));
        } catch (NumberFormatException ex) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Enter a numeric graduate ID."));
        } catch (Exception ex) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "The database could not run this check."));
        }
    }
}



// some changes happened