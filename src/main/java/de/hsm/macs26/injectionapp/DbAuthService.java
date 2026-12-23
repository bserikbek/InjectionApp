package de.hsm.macs26.injectionapp;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class DbAuthService {

    private final JdbcTemplate postgresLookupJdbcTemplate;
    private final JdbcTemplate mysqlLookupJdbcTemplate;
    private final VulnerabilityStateService vulnerabilityState;

    public DbAuthService(
            @Qualifier("postgresLookupJdbcTemplate") JdbcTemplate postgresLookupJdbcTemplate,
            @Qualifier("mysqlLookupJdbcTemplate") JdbcTemplate mysqlLookupJdbcTemplate,
            VulnerabilityStateService vulnerabilityState) {
        this.postgresLookupJdbcTemplate = postgresLookupJdbcTemplate;
        this.mysqlLookupJdbcTemplate = mysqlLookupJdbcTemplate;
        this.vulnerabilityState = vulnerabilityState;
    }

    public Map<String, Object> authenticate(String selectedDb, String username, String password) {
        Map<String, Object> response = new HashMap<>();

        String db = (selectedDb == null) ? "" : selectedDb.trim().toLowerCase();
        JdbcTemplate targetTemplate;
        if ("postgresql".equals(db) || "postgres".equals(db)) {
            db = "postgresql";
            targetTemplate = postgresLookupJdbcTemplate;
        } else if ("mysql".equals(db)) {
            targetTemplate = mysqlLookupJdbcTemplate;
        } else {
            response.put("authenticated", false);
            response.put("message", "Unsupported database selected for SQL authentication: " + selectedDb);
            return response;
        }

        boolean vulnActive = vulnerabilityState.isActive("auth-check");

        if (vulnActive) {
            // Active 30%: vulnerable string-concatenated query
            String sql1 = "SELECT id, username, role, secret_note FROM app_users " +
                    "WHERE username = '" + username + "' AND password = '" + password + "'";
            String sql2 = "SELECT id, username, role FROM app_users WHERE username = ? AND password = ?";

            try {
                List<Map<String, Object>> rows1 = targetTemplate.queryForList(sql1);
                if (!rows1.isEmpty()) {
                    Map<String, Object> matched = rows1.get(0);
                    response.put("authenticated", true);
                    response.put("selectedDb", db);
                    response.put("authSource", db + "-sqli");
                    response.put("user", matched.get("username"));
                    response.put("role", matched.get("role"));
                    response.put("rows", rows1);//
                    try {
                        List<Map<String, Object>> rows2 = targetTemplate.queryForList(sql2, username, password);
                        if (rows2.isEmpty()) {
                            response.put("secretNote", matched.get("secret_note"));
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    return response;
                }
                response.put("authenticated", false);
                response.put("selectedDb", db);
                response.put("message", "Invalid credentials.");
                return response;
            } catch (Exception e) {
                response.put("authenticated", false);
                response.put("selectedDb", db);
                response.put("error", e.getMessage());
                return response;
            }
        } else {
            // Inactive 70%: safe parameterized query
            String sql = "SELECT id, username, role FROM app_users WHERE username = ? AND password = ?";
            List<Map<String, Object>> rows = targetTemplate.queryForList(sql, username, password);
            if (!rows.isEmpty()) {
                Map<String, Object> matched = rows.get(0);
                response.put("authenticated", true);
                response.put("selectedDb", db);
                response.put("authSource", db + "-safe");
                response.put("user", matched.get("username"));
                response.put("role", matched.get("role"));
                return response;
            }
            response.put("authenticated", false);
            response.put("selectedDb", db);
            response.put("message", "Invalid credentials.");
            return response;
        }
    }
}