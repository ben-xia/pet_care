package com.petcare.repo;

import com.petcare.domain.PaymentOrder;
import com.petcare.domain.PaymentStatus;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentOrderRepository extends JpaRepository<PaymentOrder, Long> {
  Optional<PaymentOrder> findByOutTradeNo(String outTradeNo);
  Optional<PaymentOrder> findFirstByBookingIdOrderByCreatedAtDesc(Long bookingId);
  Optional<PaymentOrder> findFirstByBookingIdAndStatusOrderByCreatedAtDesc(Long bookingId, PaymentStatus status);
  List<PaymentOrder> findByBookingIdOrderByCreatedAtDesc(Long bookingId);
}
