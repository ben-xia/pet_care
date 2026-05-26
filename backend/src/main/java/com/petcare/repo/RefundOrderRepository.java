package com.petcare.repo;

import com.petcare.domain.RefundOrder;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RefundOrderRepository extends JpaRepository<RefundOrder, Long> {
  Optional<RefundOrder> findByOutRefundNo(String outRefundNo);
  List<RefundOrder> findByPaymentOrderIdOrderByCreatedAtDesc(Long paymentOrderId);
}
