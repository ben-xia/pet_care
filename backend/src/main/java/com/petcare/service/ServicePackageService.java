package com.petcare.service;

import com.petcare.common.NotFoundException;
import com.petcare.domain.ServicePackage;
import com.petcare.dto.ServicePackageRequest;
import com.petcare.repo.ServicePackageRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ServicePackageService {
  private final ServicePackageRepository repository;

  public ServicePackageService(ServicePackageRepository repository) {
    this.repository = repository;
  }

  public List<ServicePackage> enabledList() {
    return repository.findByEnabledTrueOrderBySortOrderAscIdAsc();
  }

  public List<ServicePackage> all() {
    return repository.findAll();
  }

  @Transactional
  public ServicePackage create(ServicePackageRequest request) {
    ServicePackage entity = new ServicePackage();
    apply(entity, request);
    return repository.save(entity);
  }

  @Transactional
  public ServicePackage update(Long id, ServicePackageRequest request) {
    ServicePackage entity = repository.findById(id).orElseThrow(() -> new NotFoundException("套餐不存在"));
    apply(entity, request);
    return repository.save(entity);
  }

  @Transactional
  public void delete(Long id) {
    repository.deleteById(id);
  }

  private void apply(ServicePackage entity, ServicePackageRequest request) {
    entity.setName(request.getName());
    entity.setDescription(request.getDescription());
    entity.setDisplayPriceCent(request.getDisplayPriceCent());
    entity.setDepositCent(request.getDepositCent());
    entity.setDurationMinutes(request.getDurationMinutes());
    entity.setSortOrder(request.getSortOrder());
    entity.setEnabled(request.isEnabled());
  }
}
