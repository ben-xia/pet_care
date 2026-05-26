package com.petcare.service;

import com.petcare.common.BadRequestException;
import com.petcare.common.NotFoundException;
import com.petcare.domain.AdminUser;
import com.petcare.domain.Role;
import com.petcare.dto.AdminUserRequest;
import com.petcare.dto.RoleRequest;
import com.petcare.repo.AdminUserRepository;
import com.petcare.repo.PermissionRepository;
import com.petcare.repo.RoleRepository;
import java.util.HashSet;
import java.util.List;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class AdminManagementService {
  private final AdminUserRepository adminUserRepository;
  private final RoleRepository roleRepository;
  private final PermissionRepository permissionRepository;
  private final PasswordEncoder passwordEncoder;

  public AdminManagementService(AdminUserRepository adminUserRepository, RoleRepository roleRepository,
      PermissionRepository permissionRepository, PasswordEncoder passwordEncoder) {
    this.adminUserRepository = adminUserRepository;
    this.roleRepository = roleRepository;
    this.permissionRepository = permissionRepository;
    this.passwordEncoder = passwordEncoder;
  }

  public List<AdminUser> users() {
    return adminUserRepository.findAll();
  }

  @Transactional
  public AdminUser createUser(AdminUserRequest request) {
    if (!StringUtils.hasText(request.getPassword())) {
      throw new BadRequestException("新建账号必须设置密码");
    }
    AdminUser user = new AdminUser();
    user.setUsername(request.getUsername());
    user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
    applyUser(user, request);
    return adminUserRepository.save(user);
  }

  @Transactional
  public AdminUser updateUser(Long id, AdminUserRequest request) {
    AdminUser user = adminUserRepository.findById(id).orElseThrow(() -> new NotFoundException("账号不存在"));
    if (StringUtils.hasText(request.getPassword())) {
      user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
    }
    applyUser(user, request);
    return adminUserRepository.save(user);
  }

  @Transactional
  public void deleteUser(Long id) {
    adminUserRepository.deleteById(id);
  }

  public List<Role> roles() {
    return roleRepository.findAll();
  }

  @Transactional
  public Role createRole(RoleRequest request) {
    Role role = new Role();
    role.setCode(request.getCode());
    applyRole(role, request);
    return roleRepository.save(role);
  }

  @Transactional
  public Role updateRole(Long id, RoleRequest request) {
    Role role = roleRepository.findById(id).orElseThrow(() -> new NotFoundException("角色不存在"));
    role.setCode(request.getCode());
    applyRole(role, request);
    return roleRepository.save(role);
  }

  @Transactional
  public void deleteRole(Long id) {
    roleRepository.deleteById(id);
  }

  private void applyUser(AdminUser user, AdminUserRequest request) {
    user.setDisplayName(request.getDisplayName());
    user.setEnabled(request.isEnabled());
    user.getRoles().clear();
    user.getRoles().addAll(roleRepository.findAllById(request.getRoleIds()));
  }

  private void applyRole(Role role, RoleRequest request) {
    role.setName(request.getName());
    role.getPermissions().clear();
    role.getPermissions().addAll(new HashSet<com.petcare.domain.Permission>(
        permissionRepository.findAllById(request.getPermissionIds())));
  }
}
