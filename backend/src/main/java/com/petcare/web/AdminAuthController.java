package com.petcare.web;

import com.petcare.common.ApiResponse;
import com.petcare.domain.AdminUser;
import com.petcare.dto.LoginRequest;
import com.petcare.dto.TokenResponse;
import com.petcare.repo.AdminUserRepository;
import com.petcare.security.SecurityUtils;
import com.petcare.service.AdminAuthService;
import java.util.HashMap;
import java.util.Map;
import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
public class AdminAuthController {
  private final AdminAuthService adminAuthService;
  private final AdminUserRepository adminUserRepository;

  public AdminAuthController(AdminAuthService adminAuthService, AdminUserRepository adminUserRepository) {
    this.adminAuthService = adminAuthService;
    this.adminUserRepository = adminUserRepository;
  }

  @PostMapping("/auth/login")
  public ApiResponse<TokenResponse> login(@Valid @RequestBody LoginRequest request, HttpServletRequest servletRequest) {
    return ApiResponse.ok(adminAuthService.login(request.getUsername(), request.getPassword(), servletRequest));
  }

  @PostMapping("/auth/logout")
  public ApiResponse<Void> logout() {
    return ApiResponse.ok(null);
  }

  @GetMapping("/me")
  public ApiResponse<Map<String, Object>> me() {
    AdminUser user = adminUserRepository.findById(SecurityUtils.currentUser().getId()).get();
    Map<String, Object> data = new HashMap<String, Object>();
    data.put("user", ResponseMapper.adminUser(user));
    data.put("permissions", adminAuthService.permissions(user));
    return ApiResponse.ok(data);
  }
}
