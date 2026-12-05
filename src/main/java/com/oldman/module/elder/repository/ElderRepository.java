package com.oldman.module.elder.repository;

import com.oldman.module.elder.entity.Elder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface ElderRepository extends JpaRepository<Elder, Long>, JpaSpecificationExecutor<Elder> {

    long countByCaregiverId(Long caregiverId);

    List<Elder> findByCaregiverId(Long caregiverId);
}
