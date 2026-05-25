package com.costat.backoffice.bootstrap;

import com.costat.backoffice.common.PasswordHasher;
import com.costat.backoffice.user.User;
import com.costat.backoffice.user.UserRepository;
import com.costat.backoffice.user.UserType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Component
public class AdminBootstrapRunner implements ApplicationRunner {

    private static final Logger LOGGER = LoggerFactory.getLogger(AdminBootstrapRunner.class);

    @Value("${app.bootstrap.admin.enabled:false}")
    private boolean enabled;

    @Value("${app.bootstrap.admin.name:}")
    private String name;

    @Value("${app.bootstrap.admin.email:}")
    private String email;

    @Value("${app.bootstrap.admin.password:}")
    private String password;

    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;

    public AdminBootstrapRunner(UserRepository userRepository, PasswordHasher passwordHasher) {
        this.userRepository = userRepository;
        this.passwordHasher = passwordHasher;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        LOGGER.info(AdminBootstrapRunner.class.getName() + " enabled = " + enabled);

        if (!enabled) {
            return;
        }

        validateConfiguration();

        if (userRepository.existsByEmail(email)) {
            LOGGER.info("Bootstrap admin user already exists: {}", email);
            return;
        }

        User admin = new User(
                UserType.ADMIN,
                name,
                email,
                passwordHasher.hash(password)
        );

        userRepository.save(admin);
        LOGGER.info("Bootstrap admin user created: {}", email);
    }

    private void validateConfiguration() {
        requireText(name, "app.bootstrap.admin.name");
        requireText(email, "app.bootstrap.admin.email");
        requireText(password, "app.bootstrap.admin.password");
    }

    private static void requireText(String value, String propertyName) {
        if (!StringUtils.hasText(value)) {
            throw new IllegalStateException(propertyName + " must be set when app.bootstrap.admin.enabled=true");
        }
    }
}
