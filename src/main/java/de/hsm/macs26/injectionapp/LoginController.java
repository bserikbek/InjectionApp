package de.hsm.macs26.injectionapp;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Map;


import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Controller
public class LoginController {

    private final DbAuthService dbAuthService;

    public LoginController(DbAuthService dbAuthService) {
        this.dbAuthService = dbAuthService;
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/login.html";
    }

    @PostMapping("/login")
    public String login(
            @RequestParam String selectedDb,
            @RequestParam String username,
            @RequestParam String pwd,
            HttpSession session) {

        if (username.isBlank() || pwd.isBlank()) {
            return "redirect:/login.html?error=empty";
        }

        Map<String, Object> result = dbAuthService.authenticate(selectedDb, username, pwd);
        boolean authenticated = Boolean.TRUE.equals(result.get("authenticated"));

        if (!Boolean.TRUE.equals(result.get("authenticated"))) {
            return "redirect:/login.html?error=invalid";
        }

        if (authenticated) {
            session.setAttribute("authenticated", true);
            session.setAttribute("selectedDb", result.get("selectedDb"));
            session.setAttribute("user", result.get("user"));
            session.setAttribute("role", result.get("role"));
            session.setAttribute("authSource", result.get("authSource"));
            if (result.get("secretNote") != null) {
                session.setAttribute("secretNote", result.get("secretNote"));
                return "redirect:/secret.html";
            }

//            return ResponseEntity.ok(result); Another comment. again. change, change, change more
        }

        return "redirect:/tools.html";
    }

    @GetMapping("/secret")
    public ResponseEntity<Map<String, Object>> getSecret(HttpSession session) {
        boolean authenticated =
                Boolean.TRUE.equals(session.getAttribute("authenticated"));
        Object secretNote = session.getAttribute("secretNote");

        if (!authenticated || secretNote == null) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        return ResponseEntity.ok(Map.of("secretNote", secretNote));
    }
}