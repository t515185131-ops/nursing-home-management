package com.oldman.module.caregiver.service;

import com.oldman.module.caregiver.entity.Caregiver;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface CaregiverService {

    Page<Caregiver> page(String keyword, String level, Integer status, Pageable pageable);

    List<Caregiver> listOnDuty();

    Caregiver getById(Long id);

    Caregiver create(Caregiver caregiver);

    Caregiver update(Long id, Caregiver caregiver);

    void delete(Long id);
}
