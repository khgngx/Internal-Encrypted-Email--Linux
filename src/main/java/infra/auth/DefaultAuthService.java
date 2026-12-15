package infra.auth;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Optional;
import java.util.logging.Logger;
import java.util.regex.Pattern;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

import config.AppConfig;
import core.model.Account;
import core.repository.AccountRepository;
import core.service.AuthService;

/**
 * Default implementation of AuthService
 */
public class DefaultAuthService implements AuthService {
    private static final Logger logger = Logger.getLogger(DefaultAuthService.class.getName());
    private static final String EMAIL_PATTERN = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
    private static final Pattern emailPattern = Pattern.compile(EMAIL_PATTERN);
    private static final String PBKDF2_ALGORITHM = "PBKDF2WithHmacSHA256";
    private static final String PBKDF2_PREFIX = "pbkdf2$";
    private static final int PBKDF2_ITERATIONS = 100_000;
    private static final int SALT_LENGTH = 16;
    private static final int KEY_LENGTH_BITS = 256;
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    
    private final AccountRepository accountRepository;
    private final AppConfig config;
    
    public DefaultAuthService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
        this.config = AppConfig.getInstance();
    }
    
    @Override
    public Optional<Account> login(String email, String password) {
        if (email == null || password == null) {
            return Optional.empty();
        }
        
        Optional<Account> accountOpt = accountRepository.findByEmail(email.toLowerCase().trim());
        if (accountOpt.isEmpty()) {
            logger.warning("Login attempt for non-existent email: " + email);
            return Optional.empty();
        }
        
        Account account = accountOpt.get();
        if (!account.isActive()) {
            logger.warning("Login attempt for inactive account: " + email);
            return Optional.empty();
        }
        
        // Trong GUI_REMOTE mode, thử cả plainPassword và hashedPassword
        boolean passwordValid = false;
        
        if (config.isGuiRemoteMode() && account.getPlainPassword() != null) {
            // Thử plainPassword trước (cho hMailServer accounts) bằng constant-time compare
            passwordValid = MessageDigest.isEqual(
                password.getBytes(StandardCharsets.UTF_8),
                account.getPlainPassword().getBytes(StandardCharsets.UTF_8)
            );
            logger.fine("Plain password check completed");
        }
        
        if (!passwordValid) {
            // Thử hashedPassword (cho security)
            passwordValid = verifyPassword(password, account.getPasswordHash());
            logger.fine("Hashed password check completed");
        }
        
        if (passwordValid) {
            // Update last login time
            accountRepository.updateLastLogin(account.getId());
            logger.info("Successful login: " + email);
            return Optional.of(account);
        } else {
            logger.warning("Failed login attempt: " + email);
            return Optional.empty();
        }
    }
    
    @Override
    public Account register(String email, String password, String smtpHost, int smtpPort, 
                           String imapHost, int imapPort) {
        if (!isValidEmail(email)) {
            throw new IllegalArgumentException("Invalid email format: " + email);
        }
        
        if (emailExists(email)) {
            throw new IllegalArgumentException("Email already exists: " + email);
        }
        
        if (password == null || password.trim().length() < 6) {
            throw new IllegalArgumentException("Password must be at least 6 characters");
        }
        
        // TODO: Có thể thêm kiểm tra hMailServer connection sau khi đăng ký thành công
        // Hiện tại bỏ qua để cho phép đăng ký offline, sẽ kiểm tra khi gửi mail
        logger.info("Registering account without hMailServer verification: " + email);
        
        String hashedPassword = hashPassword(password);
        
        Account account = new Account(
            email.toLowerCase().trim(),
            hashedPassword,
            smtpHost,
            smtpPort,
            imapHost,
            imapPort
        );
        
        // Trong GUI_REMOTE mode, lưu plainPassword để authenticate với hMailServer
        if (config.isGuiRemoteMode()) {
            account.setPlainPassword(password);
        }
        
        Account savedAccount = accountRepository.save(account);
        logger.info("Account registered: " + email);
        
        return savedAccount;
    }
    
    @Override
    public boolean isValidEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        
        String trimmedEmail = email.trim().toLowerCase();
        
        // Check basic email format
        if (!emailPattern.matcher(trimmedEmail).matches()) {
            return false;
        }
        
        // In CLI_LOCAL mode, check if it matches hostname pattern
        // if (config.isCliLocalMode()) {
        //     String expectedDomain = "@" + config.getHostname();
        //     if (!trimmedEmail.endsWith(expectedDomain)) {
        //         logger.warning("Email validation: Email must end with " + expectedDomain + " in CLI_LOCAL mode");
        //         return false;
        //     }
        // }
        
        return true;
    }
    
    @Override
    public boolean emailExists(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        return accountRepository.existsByEmail(email.toLowerCase().trim());
    }
    
    @Override
    public String hashPassword(String password) {
        if (password == null) {
            throw new IllegalArgumentException("Password cannot be null");
        }
        try {
            byte[] salt = new byte[SALT_LENGTH];
            SECURE_RANDOM.nextBytes(salt);
            
            byte[] derivedKey = pbkdf2(password.toCharArray(), salt, PBKDF2_ITERATIONS, KEY_LENGTH_BITS);
            
            return PBKDF2_PREFIX + PBKDF2_ITERATIONS + "$"
                    + Base64.getEncoder().encodeToString(salt) + "$"
                    + Base64.getEncoder().encodeToString(derivedKey);
            
        } catch (Exception e) {
            logger.severe("Failed to hash password: " + e.getMessage());
            throw new RuntimeException("Password hashing failed", e);
        }
    }
    
    @Override
    public boolean verifyPassword(String password, String hash) {
        if (password == null || hash == null || hash.isEmpty()) {
            return false;
        }
        try {
            if (hash.startsWith(PBKDF2_PREFIX)) {
                String[] parts = hash.split("\\$");
                if (parts.length != 4) {
                    return false;
                }
                int iterations = Integer.parseInt(parts[1]);
                if (iterations <= 0) {
                    return false;
                }
                byte[] salt = Base64.getDecoder().decode(parts[2]);
                byte[] storedHash = Base64.getDecoder().decode(parts[3]);
                byte[] computedHash = pbkdf2(password.toCharArray(), salt, iterations, storedHash.length * 8);
                return MessageDigest.isEqual(storedHash, computedHash);
            }

            // Legacy salted SHA-256 hash verification for backward compatibility
            byte[] combined = Base64.getDecoder().decode(hash);
            if (combined.length <= SALT_LENGTH) {
                return false;
            }
            
            byte[] salt = new byte[SALT_LENGTH];
            System.arraycopy(combined, 0, salt, 0, SALT_LENGTH);
            
            byte[] storedHash = new byte[combined.length - SALT_LENGTH];
            System.arraycopy(combined, SALT_LENGTH, storedHash, 0, storedHash.length);
            
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(salt);
            byte[] hashedPassword = md.digest(password.getBytes(StandardCharsets.UTF_8));
            
            return MessageDigest.isEqual(storedHash, hashedPassword);
            
        } catch (Exception e) {
            logger.warning("Failed to verify password: " + e.getMessage());
            return false;
        }
    }

    private byte[] pbkdf2(char[] password, byte[] salt, int iterations, int keyLengthBits) throws Exception {
        PBEKeySpec spec = new PBEKeySpec(password, salt, iterations, keyLengthBits);
        try {
            SecretKeyFactory skf = SecretKeyFactory.getInstance(PBKDF2_ALGORITHM);
            return skf.generateSecret(spec).getEncoded();
        } finally {
            spec.clearPassword();
        }
    }
}
