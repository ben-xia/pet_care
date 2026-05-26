package com.petcare.service;

import com.petcare.common.BadRequestException;
import com.petcare.common.NotFoundException;
import com.petcare.domain.Booking;
import com.petcare.domain.BookingStatus;
import com.petcare.domain.MpUser;
import com.petcare.domain.ServicePackage;
import com.petcare.dto.BookingRequest;
import com.petcare.repo.BookingRepository;
import com.petcare.repo.MpUserRepository;
import com.petcare.repo.ServicePackageRepository;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BookingService {
  private final BookingRepository bookingRepository;
  private final MpUserRepository mpUserRepository;
  private final ServicePackageRepository servicePackageRepository;

  public BookingService(BookingRepository bookingRepository, MpUserRepository mpUserRepository,
      ServicePackageRepository servicePackageRepository) {
    this.bookingRepository = bookingRepository;
    this.mpUserRepository = mpUserRepository;
    this.servicePackageRepository = servicePackageRepository;
  }

  @Transactional
  public Booking create(Long mpUserId, BookingRequest request) {
    MpUser user = mpUserRepository.findById(mpUserId).orElseThrow(() -> new NotFoundException("客户不存在"));
    ServicePackage servicePackage = servicePackageRepository.findById(request.getServicePackageId())
        .orElseThrow(() -> new NotFoundException("套餐不存在"));
    if (!servicePackage.isEnabled()) {
      throw new BadRequestException("套餐已下架");
    }
    Booking booking = new Booking();
    booking.setMpUser(user);
    booking.setServicePackage(servicePackage);
    booking.setOwnerName(request.getOwnerName());
    booking.setPhone(request.getPhone());
    booking.setPetType(request.getPetType());
    booking.setBookingDate(request.getBookingDate());
    booking.setTimeSlot(request.getTimeSlot());
    booking.setNote(request.getNote());
    booking.setStatus(BookingStatus.PENDING_PAYMENT);
    return bookingRepository.save(booking);
  }

  public List<Booking> myBookings(Long mpUserId) {
    return bookingRepository.findByMpUserIdOrderByCreatedAtDesc(mpUserId);
  }

  public Booking myBooking(Long mpUserId, Long id) {
    Booking booking = find(id);
    if (!booking.getMpUser().getId().equals(mpUserId)) {
      throw new NotFoundException("预约不存在");
    }
    return booking;
  }

  @Transactional
  public Booking cancelByCustomer(Long mpUserId, Long id) {
    Booking booking = myBooking(mpUserId, id);
    if (booking.getStatus() != BookingStatus.PENDING_PAYMENT && booking.getStatus() != BookingStatus.PAID) {
      throw new BadRequestException("当前状态不能取消");
    }
    booking.setStatus(BookingStatus.CANCELLED);
    return bookingRepository.save(booking);
  }

  public Page<Booking> adminPage(BookingStatus status, LocalDate date, int page, int size) {
    PageRequest pageRequest = PageRequest.of(page, size);
    if (status != null && date != null) {
      return bookingRepository.findByStatusAndBookingDate(status, date, pageRequest);
    }
    if (status != null) {
      return bookingRepository.findByStatus(status, pageRequest);
    }
    if (date != null) {
      return bookingRepository.findByBookingDate(date, pageRequest);
    }
    return bookingRepository.findAll(pageRequest);
  }

  public Booking find(Long id) {
    return bookingRepository.findById(id).orElseThrow(() -> new NotFoundException("预约不存在"));
  }

  @Transactional
  public Booking updateStatus(Long id, BookingStatus status) {
    Booking booking = find(id);
    booking.setStatus(status);
    return bookingRepository.save(booking);
  }

  @Transactional
  public Booking remark(Long id, String remark) {
    Booking booking = find(id);
    booking.setInternalRemark(remark);
    return bookingRepository.save(booking);
  }
}
