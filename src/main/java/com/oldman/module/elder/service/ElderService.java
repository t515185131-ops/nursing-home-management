package com.oldman.module.elder.service;

import com.oldman.module.elder.entity.Elder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface ElderService {

    Page<Elder> page(String keyword, Long caregiverId, String healthStatus, Integer status, Pageable pageable);

    List<Elder> listByCaregiver(Long caregiverId);

    Elder getById(Long id);

    Elder create(Elder elder);

    Elder update(Long id, Elder elder);

    void delete(Long id);
}
