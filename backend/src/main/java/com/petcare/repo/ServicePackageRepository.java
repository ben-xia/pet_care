package com.petcare.repo;

import com.petcare.domain.ServicePackage;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ServicePackageRepository extends JpaRepository<ServicePackage, Long> {
  List<ServicePackage> findByEnabledTrueOrderBySortOrderAscIdAsc();
}
