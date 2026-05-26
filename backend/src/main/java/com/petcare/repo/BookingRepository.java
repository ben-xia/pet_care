package com.petcare.repo;

import com.petcare.domain.Booking;
import com.petcare.domain.BookingStatus;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookingRepository extends JpaRepository<Booking, Long> {
  List<Booking> findByMpUserIdOrderByCreatedAtDesc(Long mpUserId);
  Page<Booking> findByStatusAndBookingDate(BookingStatus status, LocalDate bookingDate, Pageable pageable);
  Page<Booking> findByStatus(BookingStatus status, Pageable pageable);
  Page<Booking> findByBookingDate(LocalDate bookingDate, Pageable pageable);
}
