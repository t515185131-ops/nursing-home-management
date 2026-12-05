package com.oldman.module.caregiver.repository;

import com.oldman.module.caregiver.entity.Caregiver;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface CaregiverRepository extends JpaRepository<Caregiver, Long>, JpaSpecificationExecutor<Caregiver> {
}
