package com.petcare.config;

import com.petcare.domain.AdminUser;
import com.petcare.domain.Role;
import com.petcare.repo.AdminUserRepository;
import com.petcare.repo.RoleRepository;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class DataInitializer implements CommandLineRunner {
  private final AdminUserRepository adminUserRepository;
  private final RoleRepository roleRepository;
  private final PasswordEncoder passwordEncoder;
  private final String initialUsername;
  private final String initialPassword;

  public DataInitializer(AdminUserRepository adminUserRepository, RoleRepository roleRepository,
      PasswordEncoder passwordEncoder, @Value("${app.admin.initial-username}") String initialUsername,
      @Value("${app.admin.initial-password}") String initialPassword) {
    this.adminUserRepository = adminUserRepository;
    this.roleRepository = roleRepository;
    this.passwordEncoder = passwordEncoder;
    this.initialUsername = initialUsername;
    this.initialPassword = initialPassword;
  }

  @Override
  @Transactional
  public void run(String... args) {
    if (adminUserRepository.existsByUsername(initialUsername)) {
      return;
    }
    Optional<Role> role = roleRepository.findByCode("SUPER_ADMIN");
    if (!role.isPresent()) {
      return;
    }
    AdminUser user = new AdminUser();
    user.setUsername(initialUsername);
    user.setDisplayName("超级管理员");
    user.setPasswordHash(passwordEncoder.encode(initialPassword));
    user.setEnabled(true);
    user.getRoles().add(role.get());
    adminUserRepository.save(user);
  }
}
