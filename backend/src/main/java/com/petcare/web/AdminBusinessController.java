package com.petcare.web;

import com.petcare.common.ApiResponse;
import com.petcare.domain.Booking;
import com.petcare.domain.BookingStatus;
import com.petcare.domain.ServicePackage;
import com.petcare.dto.RefundRequest;
import com.petcare.dto.RemarkRequest;
import com.petcare.dto.ServicePackageRequest;
import com.petcare.dto.StatusRequest;
import com.petcare.service.BookingService;
import com.petcare.service.PaymentService;
import com.petcare.service.ServicePackageService;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
public class AdminBusinessController {
  private final ServicePackageService servicePackageService;
  private final BookingService bookingService;
  private final PaymentService paymentService;

  public AdminBusinessController(ServicePackageService servicePackageService, BookingService bookingService,
      PaymentService paymentService) {
    this.servicePackageService = servicePackageService;
    this.bookingService = bookingService;
    this.paymentService = paymentService;
  }

  @GetMapping("/service-packages")
  @PreAuthorize("hasAuthority('package:manage')")
  public ApiResponse<List<Map<String, Object>>> packages() {
    List<Map<String, Object>> data = new ArrayList<Map<String, Object>>();
    for (ServicePackage item : servicePackageService.all()) {
      data.add(ResponseMapper.servicePackage(item));
    }
    return ApiResponse.ok(data);
  }

  @PostMapping("/service-packages")
  @PreAuthorize("hasAuthority('package:manage')")
  public ApiResponse<Map<String, Object>> createPackage(@Valid @RequestBody ServicePackageRequest request) {
    return ApiResponse.ok(ResponseMapper.servicePackage(servicePackageService.create(request)));
  }

  @PatchMapping("/service-packages/{id}")
  @PreAuthorize("hasAuthority('package:manage')")
  public ApiResponse<Map<String, Object>> updatePackage(@PathVariable Long id,
      @Valid @RequestBody ServicePackageRequest request) {
    return ApiResponse.ok(ResponseMapper.servicePackage(servicePackageService.update(id, request)));
  }

  @DeleteMapping("/service-packages/{id}")
  @PreAuthorize("hasAuthority('package:manage')")
  public ApiResponse<Void> deletePackage(@PathVariable Long id) {
    servicePackageService.delete(id);
    return ApiResponse.ok(null);
  }

  @GetMapping("/bookings")
  @PreAuthorize("hasAuthority('booking:view')")
  public ApiResponse<Map<String, Object>> bookings(@RequestParam(required = false) BookingStatus status,
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
      @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
    Page<Booking> result = bookingService.adminPage(status, date, page, size);
    List<Map<String, Object>> rows = new ArrayList<Map<String, Object>>();
    for (Booking item : result.getContent()) {
      rows.add(ResponseMapper.booking(item));
    }
    Map<String, Object> data = new HashMap<String, Object>();
    data.put("content", rows);
    data.put("totalElements", result.getTotalElements());
    data.put("totalPages", result.getTotalPages());
    data.put("page", result.getNumber());
    data.put("size", result.getSize());
    return ApiResponse.ok(data);
  }

  @GetMapping("/bookings/{id}")
  @PreAuthorize("hasAuthority('booking:view')")
  public ApiResponse<Map<String, Object>> booking(@PathVariable Long id) {
    return ApiResponse.ok(ResponseMapper.booking(bookingService.find(id)));
  }

  @PatchMapping("/bookings/{id}/status")
  @PreAuthorize("hasAuthority('booking:update')")
  public ApiResponse<Map<String, Object>> status(@PathVariable Long id, @Valid @RequestBody StatusRequest request) {
    return ApiResponse.ok(ResponseMapper.booking(bookingService.updateStatus(id, BookingStatus.valueOf(request.getStatus()))));
  }

  @PatchMapping("/bookings/{id}/remark")
  @PreAuthorize("hasAuthority('booking:update')")
  public ApiResponse<Map<String, Object>> remark(@PathVariable Long id, @RequestBody RemarkRequest request) {
    return ApiResponse.ok(ResponseMapper.booking(bookingService.remark(id, request.getRemark())));
  }

  @PostMapping("/bookings/{id}/refunds")
  @PreAuthorize("hasAuthority('booking:refund')")
  public ApiResponse<Object> refund(@PathVariable Long id, @Valid @RequestBody RefundRequest request) {
    return ApiResponse.ok(paymentService.createRefund(id, request));
  }
}
