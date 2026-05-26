package com.petcare.service;

import com.petcare.common.BadRequestException;
import com.petcare.domain.AdminUser;
import com.petcare.domain.LoginLog;
import com.petcare.domain.Permission;
import com.petcare.domain.Role;
import com.petcare.dto.TokenResponse;
import com.petcare.repo.AdminUserRepository;
import com.petcare.repo.LoginLogRepository;
import com.petcare.security.JwtService;
import java.util.ArrayList;
import java.util.List;
import javax.servlet.http.HttpServletRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminAuthService {
  private final AdminUserRepository adminUserRepository;
  private final LoginLogRepository loginLogRepository;
  private final PasswordEncoder passwordEncoder;
  private final JwtService jwtService;

  public AdminAuthService(AdminUserRepository adminUserRepository, LoginLogRepository loginLogRepository,
      PasswordEncoder passwordEncoder, JwtService jwtService) {
    this.adminUserRepository = adminUserRepository;
    this.loginLogRepository = loginLogRepository;
    this.passwordEncoder = passwordEncoder;
    this.jwtService = jwtService;
  }

  @Transactional
  public TokenResponse login(String username, String password, HttpServletRequest request) {
    AdminUser user = adminUserRepository.findByUsername(username).orElse(null);
    boolean ok = user != null && user.isEnabled() && passwordEncoder.matches(password, user.getPasswordHash());
    writeLoginLog(username, request, ok, ok ? "登录成功" : "账号或密码错误");
    if (!ok) {
      throw new BadRequestException("账号或密码错误");
    }
    List<String> permissions = permissions(user);
    return new TokenResponse(jwtService.createAdminToken(user.getId(), user.getUsername(), permissions),
        user.getUsername(), permissions);
  }

  public List<String> permissions(AdminUser user) {
    List<String> permissions = new ArrayList<String>();
    for (Role role : user.getRoles()) {
      for (Permission permission : role.getPermissions()) {
        if (!permissions.contains(permission.getCode())) {
          permissions.add(permission.getCode());
        }
      }
    }
    return permissions;
  }

  private void writeLoginLog(String username, HttpServletRequest request, boolean success, String message) {
    LoginLog log = new LoginLog();
    log.setUsername(username);
    log.setIp(request.getRemoteAddr());
    log.setUserAgent(request.getHeader("User-Agent"));
    log.setSuccess(success);
    log.setMessage(message);
    loginLogRepository.save(log);
  }
}
