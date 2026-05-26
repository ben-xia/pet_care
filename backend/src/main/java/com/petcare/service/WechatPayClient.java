package com.petcare.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.petcare.common.BadRequestException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.Signature;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestTemplate;

@Component
public class WechatPayClient {
  private final ObjectMapper objectMapper = new ObjectMapper();
  private final RestTemplate restTemplate = new RestTemplate();
  private final boolean enabled;
  private final String mchId;
  private final String appId;
  private final String apiV3Key;
  private final String privateKeyPath;
  private final String merchantSerialNo;
  private final String notifyUrl;
  private final String refundNotifyUrl;
  private final String publicKeyPath;

  public WechatPayClient(@Value("${app.pay.enabled}") boolean enabled,
      @Value("${app.pay.mch-id}") String mchId,
      @Value("${app.wechat.app-id}") String appId,
      @Value("${app.pay.api-v3-key}") String apiV3Key,
      @Value("${app.pay.private-key-path}") String privateKeyPath,
      @Value("${app.pay.merchant-serial-no}") String merchantSerialNo,
      @Value("${app.pay.notify-url}") String notifyUrl,
      @Value("${app.pay.refund-notify-url}") String refundNotifyUrl,
      @Value("${app.pay.public-key-path}") String publicKeyPath) {
    this.enabled = enabled;
    this.mchId = mchId;
    this.appId = appId;
    this.apiV3Key = apiV3Key;
    this.privateKeyPath = privateKeyPath;
    this.merchantSerialNo = merchantSerialNo;
    this.notifyUrl = notifyUrl;
    this.refundNotifyUrl = refundNotifyUrl;
    this.publicKeyPath = publicKeyPath;
  }

  public boolean isEnabled() {
    return enabled;
  }

  @SuppressWarnings("unchecked")
  public String createJsapiPrepay(String outTradeNo, String description, int amountCent, String openid) {
    ensureConfigured();
    Map<String, Object> payer = new HashMap<String, Object>();
    payer.put("openid", openid);
    Map<String, Object> amount = new HashMap<String, Object>();
    amount.put("total", amountCent);
    Map<String, Object> body = new HashMap<String, Object>();
    body.put("appid", appId);
    body.put("mchid", mchId);
    body.put("description", description);
    body.put("out_trade_no", outTradeNo);
    body.put("notify_url", notifyUrl);
    body.put("payer", payer);
    body.put("amount", amount);
    Map<String, Object> response = post("https://api.mch.weixin.qq.com/v3/pay/transactions/jsapi", body);
    return String.valueOf(response.get("prepay_id"));
  }

  public Map<String, String> buildMiniProgramPayParams(String prepayId) {
    ensureConfigured();
    String timeStamp = String.valueOf(System.currentTimeMillis() / 1000);
    String nonce = UUID.randomUUID().toString().replace("-", "");
    String pkg = "prepay_id=" + prepayId;
    String message = appId + "\n" + timeStamp + "\n" + nonce + "\n" + pkg + "\n";
    Map<String, String> params = new HashMap<String, String>();
    params.put("timeStamp", timeStamp);
    params.put("nonceStr", nonce);
    params.put("package", pkg);
    params.put("signType", "RSA");
    params.put("paySign", sign(message));
    return params;
  }

  @SuppressWarnings("unchecked")
  public String createRefund(String outTradeNo, String outRefundNo, int refundCent, int totalCent, String reason) {
    ensureConfigured();
    Map<String, Object> amount = new HashMap<String, Object>();
    amount.put("refund", refundCent);
    amount.put("total", totalCent);
    amount.put("currency", "CNY");
    Map<String, Object> body = new HashMap<String, Object>();
    body.put("out_trade_no", outTradeNo);
    body.put("out_refund_no", outRefundNo);
    body.put("reason", reason);
    body.put("notify_url", refundNotifyUrl);
    body.put("amount", amount);
    Map<String, Object> response = post("https://api.mch.weixin.qq.com/v3/refund/domestic/refunds", body);
    return String.valueOf(response.get("refund_id"));
  }

  public String decryptResource(String associatedData, String nonce, String ciphertext) {
    try {
      Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
      SecretKeySpec key = new SecretKeySpec(apiV3Key.getBytes(StandardCharsets.UTF_8), "AES");
      GCMParameterSpec spec = new GCMParameterSpec(128, nonce.getBytes(StandardCharsets.UTF_8));
      cipher.init(Cipher.DECRYPT_MODE, key, spec);
      if (StringUtils.hasText(associatedData)) {
        cipher.updateAAD(associatedData.getBytes(StandardCharsets.UTF_8));
      }
      return new String(cipher.doFinal(Base64.getDecoder().decode(ciphertext)), StandardCharsets.UTF_8);
    } catch (Exception ex) {
      throw new BadRequestException("微信支付回调解密失败");
    }
  }

  public void verifyNotifySignature(String timestamp, String nonce, String signatureValue, String body) {
    if (!enabled) {
      return;
    }
    if (!StringUtils.hasText(publicKeyPath)) {
      throw new BadRequestException("微信支付平台公钥/证书未配置");
    }
    try {
      Signature signature = Signature.getInstance("SHA256withRSA");
      signature.initVerify(publicKey());
      signature.update((timestamp + "\n" + nonce + "\n" + body + "\n").getBytes(StandardCharsets.UTF_8));
      boolean ok = signature.verify(Base64.getDecoder().decode(signatureValue));
      if (!ok) {
        throw new BadRequestException("微信支付回调签名校验失败");
      }
    } catch (BadRequestException ex) {
      throw ex;
    } catch (Exception ex) {
      throw new BadRequestException("微信支付回调签名校验失败");
    }
  }

  @SuppressWarnings("unchecked")
  private Map<String, Object> post(String url, Map<String, Object> body) {
    try {
      String json = objectMapper.writeValueAsString(body);
      HttpHeaders headers = new HttpHeaders();
      headers.setContentType(MediaType.APPLICATION_JSON);
      headers.set("Authorization", authorization("POST", url.replace("https://api.mch.weixin.qq.com", ""), json));
      String response = restTemplate.postForObject(url, new HttpEntity<String>(json, headers), String.class);
      return objectMapper.readValue(response, Map.class);
    } catch (Exception ex) {
      throw new BadRequestException("微信支付请求失败: " + ex.getMessage());
    }
  }

  private String authorization(String method, String path, String body) {
    String nonce = UUID.randomUUID().toString().replace("-", "");
    String timestamp = String.valueOf(System.currentTimeMillis() / 1000);
    String message = method + "\n" + path + "\n" + timestamp + "\n" + nonce + "\n" + body + "\n";
    String signature = sign(message);
    return "WECHATPAY2-SHA256-RSA2048 mchid=\"" + mchId + "\",nonce_str=\"" + nonce
        + "\",timestamp=\"" + timestamp + "\",serial_no=\"" + merchantSerialNo
        + "\",signature=\"" + signature + "\"";
  }

  private String sign(String message) {
    try {
      Signature signature = Signature.getInstance("SHA256withRSA");
      signature.initSign(privateKey());
      signature.update(message.getBytes(StandardCharsets.UTF_8));
      return Base64.getEncoder().encodeToString(signature.sign());
    } catch (Exception ex) {
      throw new BadRequestException("微信支付签名失败");
    }
  }

  private PrivateKey privateKey() throws Exception {
    String pem = new String(Files.readAllBytes(Paths.get(privateKeyPath)), StandardCharsets.UTF_8)
        .replace("-----BEGIN PRIVATE KEY-----", "")
        .replace("-----END PRIVATE KEY-----", "")
        .replaceAll("\\s", "");
    PKCS8EncodedKeySpec spec = new PKCS8EncodedKeySpec(Base64.getDecoder().decode(pem));
    return KeyFactory.getInstance("RSA").generatePrivate(spec);
  }

  private PublicKey publicKey() throws Exception {
    String pem = new String(Files.readAllBytes(Paths.get(publicKeyPath)), StandardCharsets.UTF_8)
        .replace("-----BEGIN PUBLIC KEY-----", "")
        .replace("-----END PUBLIC KEY-----", "")
        .replace("-----BEGIN CERTIFICATE-----", "")
        .replace("-----END CERTIFICATE-----", "")
        .replaceAll("\\s", "");
    X509EncodedKeySpec spec = new X509EncodedKeySpec(Base64.getDecoder().decode(pem));
    return KeyFactory.getInstance("RSA").generatePublic(spec);
  }

  private void ensureConfigured() {
    if (!enabled) {
      throw new BadRequestException("微信支付未启用");
    }
    if (!StringUtils.hasText(mchId) || !StringUtils.hasText(appId) || !StringUtils.hasText(apiV3Key)
        || !StringUtils.hasText(privateKeyPath) || !StringUtils.hasText(merchantSerialNo)) {
      throw new BadRequestException("微信支付配置不完整");
    }
  }
}
