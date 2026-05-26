package com.petcare.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.petcare.common.BadRequestException;
import com.petcare.common.NotFoundException;
import com.petcare.domain.Booking;
import com.petcare.domain.BookingStatus;
import com.petcare.domain.PaymentOrder;
import com.petcare.domain.PaymentStatus;
import com.petcare.domain.RefundOrder;
import com.petcare.domain.RefundStatus;
import com.petcare.dto.RefundRequest;
import com.petcare.repo.BookingRepository;
import com.petcare.repo.PaymentOrderRepository;
import com.petcare.repo.RefundOrderRepository;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PaymentService {
  private final PaymentOrderRepository paymentOrderRepository;
  private final RefundOrderRepository refundOrderRepository;
  private final BookingRepository bookingRepository;
  private final WechatPayClient wechatPayClient;
  private final ObjectMapper objectMapper = new ObjectMapper();

  public PaymentService(PaymentOrderRepository paymentOrderRepository, RefundOrderRepository refundOrderRepository,
      BookingRepository bookingRepository, WechatPayClient wechatPayClient) {
    this.paymentOrderRepository = paymentOrderRepository;
    this.refundOrderRepository = refundOrderRepository;
    this.bookingRepository = bookingRepository;
    this.wechatPayClient = wechatPayClient;
  }

  @Transactional
  public Map<String, Object> createPayParams(Long bookingId, Long mpUserId) {
    Booking booking = bookingRepository.findById(bookingId).orElseThrow(() -> new NotFoundException("预约不存在"));
    if (!booking.getMpUser().getId().equals(mpUserId)) {
      throw new NotFoundException("预约不存在");
    }
    if (booking.getStatus() == BookingStatus.CANCELLED) {
      throw new BadRequestException("已取消预约不能支付");
    }
    PaymentOrder order = new PaymentOrder();
    order.setBooking(booking);
    order.setOutTradeNo("PC" + System.currentTimeMillis() + Math.abs(UUID.randomUUID().hashCode()));
    order.setAmountCent(booking.getServicePackage().getDepositCent());
    order.setStatus(PaymentStatus.PAYING);
    if (wechatPayClient.isEnabled()) {
      String prepayId = wechatPayClient.createJsapiPrepay(order.getOutTradeNo(),
          booking.getServicePackage().getName() + "预约定金", order.getAmountCent(), booking.getMpUser().getOpenid());
      order.setPrepayId(prepayId);
      paymentOrderRepository.save(order);
      Map<String, Object> data = new HashMap<String, Object>();
      data.put("paymentOrderId", order.getId());
      data.put("payParams", wechatPayClient.buildMiniProgramPayParams(prepayId));
      return data;
    }
    order.setPrepayId("dev-prepay");
    paymentOrderRepository.save(order);
    Map<String, Object> data = new HashMap<String, Object>();
    data.put("paymentOrderId", order.getId());
    data.put("payParams", null);
    data.put("message", "开发模式未启用微信支付，已创建支付单");
    return data;
  }

  @Transactional
  public void handlePaymentNotify(String timestamp, String nonce, String signature, String body) {
    try {
      wechatPayClient.verifyNotifySignature(timestamp, nonce, signature, body);
      Map<?, ?> notify = objectMapper.readValue(body, Map.class);
      Map<?, ?> resource = (Map<?, ?>) notify.get("resource");
      if (resource == null) {
        return;
      }
      String plaintext = wechatPayClient.decryptResource(String.valueOf(resource.get("associated_data")),
          String.valueOf(resource.get("nonce")), String.valueOf(resource.get("ciphertext")));
      Map<?, ?> data = objectMapper.readValue(plaintext, Map.class);
      String outTradeNo = String.valueOf(data.get("out_trade_no"));
      PaymentOrder order = paymentOrderRepository.findByOutTradeNo(outTradeNo).orElse(null);
      if (order == null || order.getStatus() == PaymentStatus.PAID) {
        return;
      }
      order.setTransactionId(String.valueOf(data.get("transaction_id")));
      order.setStatus(PaymentStatus.PAID);
      order.setPaidAt(LocalDateTime.now());
      order.setCallbackAt(LocalDateTime.now());
      order.setRawNotify(body);
      order.getBooking().setStatus(BookingStatus.PAID);
      paymentOrderRepository.save(order);
      bookingRepository.save(order.getBooking());
    } catch (Exception ex) {
      throw new BadRequestException("支付回调处理失败");
    }
  }

  @Transactional
  public RefundOrder createRefund(Long bookingId, RefundRequest request) {
    PaymentOrder payment = paymentOrderRepository
        .findFirstByBookingIdAndStatusOrderByCreatedAtDesc(bookingId, PaymentStatus.PAID)
        .orElseThrow(() -> new BadRequestException("没有可退款的支付单"));
    if (request.getAmountCent() > payment.getAmountCent()) {
      throw new BadRequestException("退款金额不能超过支付金额");
    }
    RefundOrder refund = new RefundOrder();
    refund.setPaymentOrder(payment);
    refund.setOutRefundNo("RF" + System.currentTimeMillis() + Math.abs(UUID.randomUUID().hashCode()));
    refund.setRefundAmountCent(request.getAmountCent());
    refund.setReason(request.getReason());
    refund.setStatus(RefundStatus.PROCESSING);
    if (wechatPayClient.isEnabled()) {
      String refundId = wechatPayClient.createRefund(payment.getOutTradeNo(), refund.getOutRefundNo(),
          refund.getRefundAmountCent(), payment.getAmountCent(), refund.getReason());
      refund.setRefundId(refundId);
    }
    payment.setStatus(PaymentStatus.REFUNDING);
    paymentOrderRepository.save(payment);
    return refundOrderRepository.save(refund);
  }

  @Transactional
  public void handleRefundNotify(String timestamp, String nonce, String signature, String body) {
    try {
      wechatPayClient.verifyNotifySignature(timestamp, nonce, signature, body);
      Map<?, ?> notify = objectMapper.readValue(body, Map.class);
      Map<?, ?> resource = (Map<?, ?>) notify.get("resource");
      if (resource == null) {
        return;
      }
      String plaintext = wechatPayClient.decryptResource(String.valueOf(resource.get("associated_data")),
          String.valueOf(resource.get("nonce")), String.valueOf(resource.get("ciphertext")));
      Map<?, ?> data = objectMapper.readValue(plaintext, Map.class);
      String outRefundNo = String.valueOf(data.get("out_refund_no"));
      RefundOrder refund = refundOrderRepository.findByOutRefundNo(outRefundNo).orElse(null);
      if (refund == null || refund.getStatus() == RefundStatus.SUCCESS) {
        return;
      }
      refund.setRefundId(String.valueOf(data.get("refund_id")));
      refund.setStatus("SUCCESS".equals(String.valueOf(data.get("refund_status"))) ? RefundStatus.SUCCESS : RefundStatus.FAILED);
      refund.setCallbackAt(LocalDateTime.now());
      refund.setRawNotify(body);
      if (refund.getStatus() == RefundStatus.SUCCESS) {
        refund.getPaymentOrder().setStatus(PaymentStatus.REFUNDED);
      }
      refundOrderRepository.save(refund);
      paymentOrderRepository.save(refund.getPaymentOrder());
    } catch (Exception ex) {
      throw new BadRequestException("退款回调处理失败");
    }
  }
}
