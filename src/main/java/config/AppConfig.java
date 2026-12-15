package config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;
import java.util.logging.Logger;

/**
 * Application configuration manager supporting different modes
 */
public class AppConfig {
    private static final Logger logger = Logger.getLogger(AppConfig.class.getName());
    private static volatile AppConfig instance;
    private Properties properties;
    
    public enum AppMode {
        GUI_REMOTE,  // GUI app connecting to remote mail server
        CLI_LOCAL,   // CLI app using local mail server with system users
        DEMO         // Demo mode with mock data
    }
    
    private AppConfig() {
        loadConfig();
    }
    
    public static AppConfig getInstance() {
        AppConfig result = instance;
        if (result == null) {
            synchronized (AppConfig.class) {
                result = instance;
                if (result == null) {
                    result = new AppConfig();
                    instance = result;
                }
            }
        }
        return result;
    }
    
    private void loadConfig() {
        properties = new Properties();
        
        // Try to load from application.properties
        try (InputStream is = getClass().getClassLoader().getResourceAsStream("application.properties")) {
            if (is != null) {
                properties.load(is);
                logger.info("Loaded configuration from application.properties (mode=" + properties.getProperty("app.mode", "DEMO") + ")");
            } else {
                logger.info("No application.properties found, using defaults");
            }
        } catch (IOException e) {
            logger.warning("Failed to load application.properties: " + e.getMessage());
        }
        
        // Override with system properties if available
        properties.putAll(System.getProperties());
    }
    
    public AppMode getAppMode() {
        String mode = properties.getProperty("app.mode", "DEMO");
        try {
            return AppMode.valueOf(mode.toUpperCase());
        } catch (IllegalArgumentException e) {
            logger.warning("Invalid app mode: " + mode + ", defaulting to DEMO");
            return AppMode.DEMO;
        }
    }
    
    public boolean isDemoMode() {
        return getAppMode() == AppMode.DEMO;
    }
    
    public boolean isGuiRemoteMode() {
        return getAppMode() == AppMode.GUI_REMOTE;
    }
    
    public boolean isCliLocalMode() {
        return getAppMode() == AppMode.CLI_LOCAL;
    }
    
    // Mail server configuration
    public String getSmtpHost() {
        AppMode mode = getAppMode();
        switch (mode) {
            case GUI_REMOTE:
                return properties.getProperty("mail.smtp.host.remote", "your-server-ip");
            case CLI_LOCAL:
                return properties.getProperty("mail.smtp.host.local", "localhost");
            case DEMO:
            default:
                return properties.getProperty("mail.smtp.host.demo", "localhost");
        }
    }
    
    public int getSmtpPort() {
        AppMode mode = getAppMode();
        switch (mode) {
            case GUI_REMOTE:
                return getIntProperty("mail.smtp.port.remote", 587);
            case CLI_LOCAL:
                return getIntProperty("mail.smtp.port.local", 25);
            case DEMO:
            default:
                return getIntProperty("mail.smtp.port.demo", 3025);
        }
    }
    
    public String getImapHost() {
        AppMode mode = getAppMode();
        switch (mode) {
            case GUI_REMOTE:
                return properties.getProperty("mail.imap.host.remote", "your-server-ip");
            case CLI_LOCAL:
                return properties.getProperty("mail.imap.host.local", "localhost");
            case DEMO:
            default:
                return properties.getProperty("mail.imap.host.demo", "localhost");
        }
    }
    
    public int getImapPort() {
        AppMode mode = getAppMode();
        switch (mode) {
            case GUI_REMOTE:
                return getIntProperty("mail.imap.port.remote", 993);
            case CLI_LOCAL:
                return getIntProperty("mail.imap.port.local", 143);
            case DEMO:
            default:
                return getIntProperty("mail.imap.port.demo", 3143);
        }
    }

    private int getIntProperty(String key, int defaultValue) {
        String raw = properties.getProperty(key);
        if (raw == null || raw.trim().isEmpty()) {
            return defaultValue;
        }
        try {
            int parsed = Integer.parseInt(raw.trim());
            if (parsed <= 0 || parsed > 65535) {
                logger.warning("Out-of-range port for " + key + ": " + raw + ", using default " + defaultValue);
                return defaultValue;
            }
            return parsed;
        } catch (NumberFormatException e) {
            logger.warning("Invalid integer for " + key + ": " + raw + ", using default " + defaultValue);
            return defaultValue;
        }
    }
    
    // Database configuration
    public String getDbUrl() {
        return properties.getProperty("db.url", "jdbc:postgresql://localhost:5432/securemail");
    }
    
    public String getDbUser() {
        return properties.getProperty("db.user", "securemail");
    }
    
    public String getDbPassword() {
        return properties.getProperty("db.password", "secret");
    }
    
    // Get current system user for CLI mode
    public String getCurrentSystemUser() {
        return System.getProperty("user.name");
    }
    
    public String getHostname() {
        try {
            return java.net.InetAddress.getLocalHost().getHostName();
        } catch (Exception e) {
            return "localhost";
        }
    }
    
    // Generate email address based on mode
    public String generateEmailAddress(String username) {
        AppMode mode = getAppMode();
        switch (mode) {
            case GUI_REMOTE:
                return username + "@" + properties.getProperty("mail.domain.remote", "yourdomain.com");
            case CLI_LOCAL:
                return username + "@" + getHostname();
            case DEMO:
            default:
                return username + "@localhost";
        }
    }
}
