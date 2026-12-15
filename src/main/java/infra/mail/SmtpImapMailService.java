package infra.mail;

import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.logging.Logger;

import config.AppConfig;
import core.service.MailService;
import jakarta.mail.Folder;
import jakarta.mail.Message;
import jakarta.mail.Session;
import jakarta.mail.Store;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

/**
 * SMTP/IMAP implementation of MailService using real mail servers
 */
public class SmtpImapMailService implements MailService {
    private static final Logger logger = Logger.getLogger(SmtpImapMailService.class.getName());
    private final AppConfig config;
    
    public SmtpImapMailService() {
        this.config = AppConfig.getInstance();
    }
    
    @Override
    public void sendMail(String from, String password, String to, String subject, String body) throws Exception {
        Properties props = new Properties();
        
        // Configure SMTP properties based on app mode
        String smtpHost = config.getSmtpHost();
        int smtpPort = config.getSmtpPort();
        
        props.put("mail.smtp.host", smtpHost);
        props.put("mail.smtp.port", String.valueOf(smtpPort));
        
        // Configure authentication and security based on mode
        if (config.isGuiRemoteMode()) {
            // For hMailServer, configure properly
            props.put("mail.smtp.auth", "true");
            props.put("mail.smtp.connectiontimeout", "10000");
            props.put("mail.smtp.timeout", "10000");
            
            if (smtpPort == 587) {
                // Port 587 - STARTTLS
                props.put("mail.smtp.starttls.enable", "true");
                props.put("mail.smtp.starttls.required", "false"); // hMailServer có thể không yêu cầu TLS
            } else if (smtpPort == 465) {
                // Port 465 - SSL
                props.put("mail.smtp.ssl.enable", "true");
            } else {
                // Port 25 - Plain hoặc STARTTLS optional
                props.put("mail.smtp.starttls.enable", "false");
            }
        } else if (config.isCliLocalMode()) {
            // For local server, minimal security
            props.put("mail.smtp.auth", "false");
        } else {
            // Demo mode - no auth
            props.put("mail.smtp.auth", "false");
        }
        
        Session session;
        if (props.getProperty("mail.smtp.auth", "false").equals("true")) {
            session = Session.getInstance(props, new jakarta.mail.Authenticator() {
                @Override
                protected jakarta.mail.PasswordAuthentication getPasswordAuthentication() {
                    return new jakarta.mail.PasswordAuthentication(from, password);
                }
            });
        } else {
            session = Session.getInstance(props);
        }
        
        MimeMessage message = new MimeMessage(session);
        message.setFrom(new InternetAddress(from));
        message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(to));
        message.setSubject(subject, "UTF-8");
        message.setText(body, "UTF-8");
        
        Transport.send(message);
        logger.info(() -> "Mail sent: " + from + " -> " + to + " [" + subject + "]");
    }

    @Override
    public List<Message> fetchInbox(String email, String password) throws Exception {
        Properties props = new Properties();

        String imapHost = config.getImapHost();
        int imapPort = config.getImapPort();

        props.put("mail.imap.host", imapHost);
        props.put("mail.imap.port", String.valueOf(imapPort));
        props.put("mail.imap.connectiontimeout", "10000");
        props.put("mail.imap.timeout", "10000");

        // Security config based on mode and port
        if (config.isGuiRemoteMode() && imapPort == 993) {
            props.put("mail.imap.ssl.enable", "true");
        } else {
            props.put("mail.imap.ssl.enable", "false");
        }

        Session session = Session.getInstance(props);
        String imapUser = email;
        if (config.isCliLocalMode()) {
            int atIndex = email.indexOf('@');
            if (atIndex > 0) {
                imapUser = email.substring(0, atIndex);
            }
        }

        List<Message> result = new ArrayList<>();

        try (Store store = session.getStore("imap")) {
            store.connect(imapHost, imapUser, password);

            Folder defaultFolder = store.getDefaultFolder();
            Folder[] allFolders = defaultFolder.list("*");

            for (Folder folder : allFolders) {
                if ((folder.getType() & Folder.HOLDS_MESSAGES) == 0) {
                    continue;
                }
                try {
                    folder.open(Folder.READ_ONLY);
                    int messageCount = folder.getMessageCount();
                    logger.fine("Folder [" + folder.getFullName() + "] has " + messageCount + " message(s)");

                    if (messageCount > 0 && folder.getFullName().equalsIgnoreCase("INBOX")) {
                        Message[] msgs = folder.getMessages();
                        for (Message msg : msgs) {
                            // Copy into detached MimeMessage so content remains readable after closing folder/store
                            if (msg instanceof MimeMessage) {
                                result.add(new MimeMessage((MimeMessage) msg));
                            } else {
                                result.add(msg);
                            }
                        }
                    }
                } catch (Exception ex) {
                    logger.warning("Could not read folder " + folder.getFullName() + ": " + ex.getMessage());
                } finally {
                    if (folder.isOpen()) {
                        try {
                            folder.close(false);
                        } catch (Exception closeEx) {
                            logger.warning("Failed to close folder " + folder.getFullName() + ": " + closeEx.getMessage());
                        }
                    }
                }
            }
        }

        return result;
    }
    
    @Override
    public boolean testConnection(String email, String password) {
        try {
            // Test SMTP connection
            Properties smtpProps = new Properties();
            int smtpPort = config.getSmtpPort();
            smtpProps.put("mail.smtp.host", config.getSmtpHost());
            smtpProps.put("mail.smtp.port", String.valueOf(smtpPort));
            smtpProps.put("mail.smtp.auth", config.isGuiRemoteMode() ? "true" : "false");

            if (config.isGuiRemoteMode()) {
                if (smtpPort == 587) {
                    smtpProps.put("mail.smtp.starttls.enable", "true");
                    smtpProps.put("mail.smtp.starttls.required", "false");
                } else if (smtpPort == 465) {
                    smtpProps.put("mail.smtp.ssl.enable", "true");
                }
            }

            // Use shorter timeouts to avoid long hangs during CLI login
            String smtpTimeout = config.isCliLocalMode() ? "2000" : "5000"; // ms
            smtpProps.put("mail.smtp.connectiontimeout", smtpTimeout);
            smtpProps.put("mail.smtp.timeout", smtpTimeout);
            
            Session smtpSession = Session.getInstance(smtpProps);
            try (Transport transport = smtpSession.getTransport("smtp")) {
                if (config.isGuiRemoteMode()) {
                    transport.connect(config.getSmtpHost(), email, password);
                } else {
                    transport.connect(config.getSmtpHost(), null, null);
                }
            }
            
            // Test IMAP connection
            Properties imapProps = new Properties();
            int imapPort = config.getImapPort();
            imapProps.put("mail.imap.host", config.getImapHost());
            imapProps.put("mail.imap.port", String.valueOf(imapPort));
            if (config.isGuiRemoteMode() && imapPort == 993) {
                imapProps.put("mail.imap.ssl.enable", "true");
            }

            String imapTimeout = config.isCliLocalMode() ? "2000" : "5000"; // ms
            imapProps.put("mail.imap.connectiontimeout", imapTimeout);
            imapProps.put("mail.imap.timeout", imapTimeout);
            
            Session imapSession = Session.getInstance(imapProps);
            try (Store store = imapSession.getStore("imap")) {
                String imapUser = email;
                if (config.isCliLocalMode()) {
                    int atIndex = email.indexOf('@');
                    if (atIndex > 0) {
                        imapUser = email.substring(0, atIndex);
                    }
                }
                store.connect(config.getImapHost(), imapUser, password);
            }
            
            logger.info("Mail server connection test successful for: " + email);
            return true;
            
        } catch (Exception e) {
            logger.warning(() -> "Mail server connection test failed for " + email + ": " + e.getMessage());
            return false;
        }
    }
}
