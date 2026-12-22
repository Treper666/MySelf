package com.myself.portfolio.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.myself.portfolio.dto.ProfileDto;
import com.myself.portfolio.entity.AdminUser;
import com.myself.portfolio.repository.AdminUserRepository;
import com.myself.portfolio.repository.SiteProfileRepository;
import com.myself.portfolio.service.ProfileService;
import java.io.InputStream;
import java.time.Instant;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final AdminUserRepository adminUserRepository;
    private final SiteProfileRepository siteProfileRepository;
    private final PasswordEncoder passwordEncoder;
    private final ObjectMapper objectMapper;
    private final ProfileService profileService;
    private final String defaultUsername;
    private final String defaultPassword;

    public DataInitializer(
        AdminUserRepository adminUserRepository,
        SiteProfileRepository siteProfileRepository,
        PasswordEncoder passwordEncoder,
        ObjectMapper objectMapper,
        ProfileService profileService,
        @Value("${app.admin.default-username:admin}") String defaultUsername,
        @Value("${app.admin.default-password:admin123}") String defaultPassword
    ) {
        this.adminUserRepository = adminUserRepository;
        this.siteProfileRepository = siteProfileRepository;
        this.passwordEncoder = passwordEncoder;
        this.objectMapper = objectMapper;
        this.profileService = profileService;
        this.defaultUsername = defaultUsername;
        this.defaultPassword = defaultPassword;
    }

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        if (adminUserRepository.count() == 0) {
            AdminUser admin = new AdminUser();
            admin.setUsername(defaultUsername);
            admin.setPasswordHash(passwordEncoder.encode(defaultPassword));
            admin.setCreatedAt(Instant.now());
            adminUserRepository.save(admin);
            log.warn("已创建默认管理员账号 '{}'，请登录后立即修改密码。", defaultUsername);
        }

        if (siteProfileRepository.count() == 0) {
            try (InputStream input = new ClassPathResource("seed/profile.json").getInputStream()) {
                ProfileDto seed = objectMapper.readValue(input, ProfileDto.class);
                profileService.seedIfEmpty(seed);
                log.info("已从 seed/profile.json 初始化个人资料数据。");
            }
        }
    }
}