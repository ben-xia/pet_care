package com.petcare.web;

import com.petcare.service.PaymentService;
import java.util.Collections;
import java.util.Map;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/pay/wechat")
public class WechatPayNotifyController {
  private final PaymentService paymentService;

  public WechatPayNotifyController(PaymentService paymentService) {
    this.paymentService = paymentService;
  }

  @PostMapping("/notify")
  public Map<String, String> notify(@RequestHeader("Wechatpay-Timestamp") String timestamp,
      @RequestHeader("Wechatpay-Nonce") String nonce,
      @RequestHeader("Wechatpay-Signature") String signature,
      @RequestBody String body) {
    paymentService.handlePaymentNotify(timestamp, nonce, signature, body);
    return Collections.singletonMap("code", "SUCCESS");
  }

  @PostMapping("/refund-notify")
  public Map<String, String> refundNotify(@RequestHeader("Wechatpay-Timestamp") String timestamp,
      @RequestHeader("Wechatpay-Nonce") String nonce,
      @RequestHeader("Wechatpay-Signature") String signature,
      @RequestBody String body) {
    paymentService.handleRefundNotify(timestamp, nonce, signature, body);
    return Collections.singletonMap("code", "SUCCESS");
  }
}
