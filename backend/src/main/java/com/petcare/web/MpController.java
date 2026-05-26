package com.petcare.web;

import com.petcare.common.ApiResponse;
import com.petcare.domain.Booking;
import com.petcare.domain.ServicePackage;
import com.petcare.dto.BookingRequest;
import com.petcare.dto.MpLoginRequest;
import com.petcare.dto.TokenResponse;
import com.petcare.security.SecurityUtils;
import com.petcare.service.BookingService;
import com.petcare.service.MpAuthService;
import com.petcare.service.PaymentService;
import com.petcare.service.ServicePackageService;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/mp")
public class MpController {
  private final MpAuthService mpAuthService;
  private final ServicePackageService servicePackageService;
  private final BookingService bookingService;
  private final PaymentService paymentService;

  public MpController(MpAuthService mpAuthService, ServicePackageService servicePackageService,
      BookingService bookingService, PaymentService paymentService) {
    this.mpAuthService = mpAuthService;
    this.servicePackageService = servicePackageService;
    this.bookingService = bookingService;
    this.paymentService = paymentService;
  }

  @PostMapping("/auth/login")
  public ApiResponse<TokenResponse> login(@Valid @RequestBody MpLoginRequest request) {
    return ApiResponse.ok(mpAuthService.login(request.getCode()));
  }

  @GetMapping("/service-packages")
  public ApiResponse<List<Map<String, Object>>> servicePackages() {
    List<Map<String, Object>> data = new ArrayList<Map<String, Object>>();
    for (ServicePackage item : servicePackageService.enabledList()) {
      data.add(ResponseMapper.servicePackage(item));
    }
    return ApiResponse.ok(data);
  }

  @PostMapping("/bookings")
  public ApiResponse<Map<String, Object>> createBooking(@Valid @RequestBody BookingRequest request) {
    Booking booking = bookingService.create(SecurityUtils.currentUser().getId(), request);
    return ApiResponse.ok(ResponseMapper.booking(booking));
  }

  @PostMapping("/bookings/{id}/pay")
  public ApiResponse<Map<String, Object>> pay(@PathVariable Long id) {
    return ApiResponse.ok(paymentService.createPayParams(id, SecurityUtils.currentUser().getId()));
  }

  @GetMapping("/bookings")
  public ApiResponse<List<Map<String, Object>>> myBookings() {
    List<Map<String, Object>> data = new ArrayList<Map<String, Object>>();
    for (Booking item : bookingService.myBookings(SecurityUtils.currentUser().getId())) {
      data.add(ResponseMapper.booking(item));
    }
    return ApiResponse.ok(data);
  }

  @GetMapping("/bookings/{id}")
  public ApiResponse<Map<String, Object>> myBooking(@PathVariable Long id) {
    return ApiResponse.ok(ResponseMapper.booking(bookingService.myBooking(SecurityUtils.currentUser().getId(), id)));
  }

  @PatchMapping("/bookings/{id}/cancel")
  public ApiResponse<Map<String, Object>> cancel(@PathVariable Long id) {
    return ApiResponse.ok(ResponseMapper.booking(bookingService.cancelByCustomer(SecurityUtils.currentUser().getId(), id)));
  }
}
