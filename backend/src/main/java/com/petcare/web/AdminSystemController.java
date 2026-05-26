package com.petcare.web;

import com.petcare.common.ApiResponse;
import com.petcare.domain.AdminUser;
import com.petcare.domain.Role;
import com.petcare.dto.AdminUserRequest;
import com.petcare.dto.RoleRequest;
import com.petcare.repo.PermissionRepository;
import com.petcare.service.AdminManagementService;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
public class AdminSystemController {
  private final AdminManagementService service;
  private final PermissionRepository permissionRepository;

  public AdminSystemController(AdminManagementService service, PermissionRepository permissionRepository) {
    this.service = service;
    this.permissionRepository = permissionRepository;
  }

  @GetMapping("/users")
  @PreAuthorize("hasAuthority('user:manage')")
  public ApiResponse<List<Map<String, Object>>> users() {
    List<Map<String, Object>> data = new ArrayList<Map<String, Object>>();
    for (AdminUser item : service.users()) {
      data.add(ResponseMapper.adminUser(item));
    }
    return ApiResponse.ok(data);
  }

  @PostMapping("/users")
  @PreAuthorize("hasAuthority('user:manage')")
  public ApiResponse<Map<String, Object>> createUser(@Valid @RequestBody AdminUserRequest request) {
    return ApiResponse.ok(ResponseMapper.adminUser(service.createUser(request)));
  }

  @PatchMapping("/users/{id}")
  @PreAuthorize("hasAuthority('user:manage')")
  public ApiResponse<Map<String, Object>> updateUser(@PathVariable Long id, @Valid @RequestBody AdminUserRequest request) {
    return ApiResponse.ok(ResponseMapper.adminUser(service.updateUser(id, request)));
  }

  @DeleteMapping("/users/{id}")
  @PreAuthorize("hasAuthority('user:manage')")
  public ApiResponse<Void> deleteUser(@PathVariable Long id) {
    service.deleteUser(id);
    return ApiResponse.ok(null);
  }

  @GetMapping("/roles")
  @PreAuthorize("hasAuthority('role:manage')")
  public ApiResponse<List<Map<String, Object>>> roles() {
    List<Map<String, Object>> data = new ArrayList<Map<String, Object>>();
    for (Role item : service.roles()) {
      data.add(ResponseMapper.role(item));
    }
    return ApiResponse.ok(data);
  }

  @PostMapping("/roles")
  @PreAuthorize("hasAuthority('role:manage')")
  public ApiResponse<Map<String, Object>> createRole(@Valid @RequestBody RoleRequest request) {
    return ApiResponse.ok(ResponseMapper.role(service.createRole(request)));
  }

  @PatchMapping("/roles/{id}")
  @PreAuthorize("hasAuthority('role:manage')")
  public ApiResponse<Map<String, Object>> updateRole(@PathVariable Long id, @Valid @RequestBody RoleRequest request) {
    return ApiResponse.ok(ResponseMapper.role(service.updateRole(id, request)));
  }

  @DeleteMapping("/roles/{id}")
  @PreAuthorize("hasAuthority('role:manage')")
  public ApiResponse<Void> deleteRole(@PathVariable Long id) {
    service.deleteRole(id);
    return ApiResponse.ok(null);
  }

  @GetMapping("/permissions")
  @PreAuthorize("hasAuthority('role:manage')")
  public ApiResponse<Object> permissions() {
    return ApiResponse.ok(permissionRepository.findAll());
  }
}
