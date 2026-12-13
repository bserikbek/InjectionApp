package de.hsm.macs26.injectionapp.config;


import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import java.util.ArrayList;
import java.util.List;

@Component
@ConfigurationProperties(prefix = "lab")
public class LabProperties {

    private double activationRate = 0.30;
    private AppAuth appAuth = new AppAuth();
    private List<String> vulnerabilities = new ArrayList<>();

    public double getActivationRate() { return activationRate; }
    public void setActivationRate(double activationRate) { this.activationRate = activationRate; }

    public AppAuth getAppAuth() { return appAuth; }
    public void setAppAuth(AppAuth appAuth) { this.appAuth = appAuth; }

    public List<String> getVulnerabilities() { return vulnerabilities; }
    public void setVulnerabilities(List<String> vulnerabilities) { this.vulnerabilities = vulnerabilities; }

    public static class AppAuth {
        private String username = "labadmin";
        private String password = "ChangeMeInApp123!";

        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }

        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
    }
}