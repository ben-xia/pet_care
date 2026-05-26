package com.petcare.service;

import com.petcare.common.BadRequestException;
import com.petcare.domain.MpUser;
import com.petcare.dto.TokenResponse;
import com.petcare.repo.MpUserRepository;
import com.petcare.security.JwtService;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestTemplate;

@Service
public class MpAuthService {
  private final MpUserRepository mpUserRepository;
  private final JwtService jwtService;
  private final RestTemplate restTemplate = new RestTemplate();
  private final String appId;
  private final String appSecret;

  public MpAuthService(MpUserRepository mpUserRepository, JwtService jwtService,
      @Value("${app.wechat.app-id}") String appId, @Value("${app.wechat.app-secret}") String appSecret) {
    this.mpUserRepository = mpUserRepository;
    this.jwtService = jwtService;
    this.appId = appId;
    this.appSecret = appSecret;
  }

  @Transactional
  public TokenResponse login(String code) {
    String openid = resolveOpenid(code);
    LocalDateTime now = LocalDateTime.now();
    MpUser user = mpUserRepository.findByOpenid(openid).orElse(null);
    if (user == null) {
      user = new MpUser();
      user.setOpenid(openid);
      user.setFirstLoginAt(now);
    }
    user.setLastLoginAt(now);
    mpUserRepository.save(user);
    return new TokenResponse(jwtService.createMpToken(user.getId(), openid), openid, Collections.<String>emptyList());
  }

  @SuppressWarnings("unchecked")
  private String resolveOpenid(String code) {
    if (!StringUtils.hasText(appId) || !StringUtils.hasText(appSecret)) {
      if (code.startsWith("dev-")) {
        return "dev-openid-" + Math.abs(code.hashCode());
      }
      throw new BadRequestException("微信小程序 appid/secret 未配置");
    }
    String url = "https://api.weixin.qq.com/sns/jscode2session?appid=" + appId
        + "&secret=" + appSecret + "&js_code=" + code + "&grant_type=authorization_code";
    Map<String, Object> response = restTemplate.getForObject(url, Map.class);
    if (response == null || response.get("openid") == null) {
      throw new BadRequestException("微信登录失败");
    }
    return String.valueOf(response.get("openid"));
  }
}
