package com.petcare.repo;

import com.petcare.domain.MpUser;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MpUserRepository extends JpaRepository<MpUser, Long> {
  Optional<MpUser> findByOpenid(String openid);
}
