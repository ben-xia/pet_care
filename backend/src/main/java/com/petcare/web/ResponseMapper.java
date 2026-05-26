package com.petcare.web;

import com.petcare.domain.AdminUser;
import com.petcare.domain.Booking;
import com.petcare.domain.Permission;
import com.petcare.domain.Role;
import com.petcare.domain.ServicePackage;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class ResponseMapper {
  private ResponseMapper() {
  }

  public static Map<String, Object> servicePackage(ServicePackage item) {
    Map<String, Object> map = new HashMap<String, Object>();
    map.put("id", item.getId());
    map.put("name", item.getName());
    map.put("description", item.getDescription());
    map.put("displayPriceCent", item.getDisplayPriceCent());
    map.put("depositCent", item.getDepositCent());
    map.put("durationMinutes", item.getDurationMinutes());
    map.put("sortOrder", item.getSortOrder());
    map.put("enabled", item.isEnabled());
    return map;
  }

  public static Map<String, Object> booking(Booking item) {
    Map<String, Object> map = new HashMap<String, Object>();
    map.put("id", item.getId());
    map.put("ownerName", item.getOwnerName());
    map.put("phone", item.getPhone());
    map.put("petType", item.getPetType());
    map.put("bookingDate", String.valueOf(item.getBookingDate()));
    map.put("timeSlot", item.getTimeSlot());
    map.put("note", item.getNote());
    map.put("internalRemark", item.getInternalRemark());
    map.put("status", String.valueOf(item.getStatus()));
    map.put("servicePackage", servicePackage(item.getServicePackage()));
    map.put("createdAt", String.valueOf(item.getCreatedAt()));
    map.put("updatedAt", String.valueOf(item.getUpdatedAt()));
    return map;
  }

  public static Map<String, Object> adminUser(AdminUser item) {
    Map<String, Object> map = new HashMap<String, Object>();
    map.put("id", item.getId());
    map.put("username", item.getUsername());
    map.put("displayName", item.getDisplayName());
    map.put("enabled", item.isEnabled());
    List<Map<String, Object>> roles = new ArrayList<Map<String, Object>>();
    for (Role role : item.getRoles()) {
      roles.add(role(role));
    }
    map.put("roles", roles);
    return map;
  }

  public static Map<String, Object> role(Role item) {
    Map<String, Object> map = new HashMap<String, Object>();
    map.put("id", item.getId());
    map.put("code", item.getCode());
    map.put("name", item.getName());
    List<Map<String, Object>> permissions = new ArrayList<Map<String, Object>>();
    for (Permission permission : item.getPermissions()) {
      Map<String, Object> p = new HashMap<String, Object>();
      p.put("id", permission.getId());
      p.put("code", permission.getCode());
      p.put("name", permission.getName());
      p.put("type", permission.getType());
      permissions.add(p);
    }
    map.put("permissions", permissions);
    return map;
  }
}
