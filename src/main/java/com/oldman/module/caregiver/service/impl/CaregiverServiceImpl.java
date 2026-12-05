package com.oldman.module.caregiver.service.impl;

import com.oldman.common.BusinessException;
import com.oldman.module.caregiver.entity.Caregiver;
import com.oldman.module.caregiver.repository.CaregiverRepository;
import com.oldman.module.caregiver.service.CaregiverService;
import com.oldman.module.elder.repository.ElderRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class CaregiverServiceImpl implements CaregiverService {

    private final CaregiverRepository caregiverRepository;
    private final ElderRepository elderRepository;

    public CaregiverServiceImpl(CaregiverRepository caregiverRepository, ElderRepository elderRepository) {
        this.caregiverRepository = caregiverRepository;
        this.elderRepository = elderRepository;
    }

    @Override
    public Page<Caregiver> page(String keyword, String level, Integer status, Pageable pageable) {
        Specification<Caregiver> spec = (root, query, cb) -> {
            List<jakarta.persistence.criteria.Predicate> predicates = new ArrayList<>();
            if (StringUtils.hasText(keyword)) {
                String like = "%" + keyword.trim() + "%";
                predicates.add(cb.or(cb.like(root.get("name"), like), cb.like(root.get("phone"), like)));
            }
            if (level != null) {
                predicates.add(cb.equal(root.get("level"), level));
            }
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            return cb.and(predicates.toArray(new jakarta.persistence.criteria.Predicate[0]));
        };
        Page<Caregiver> page = caregiverRepository.findAll(spec, pageable);
        fillElderCounts(page.getContent());
        return page;
    }

    @Override
    public List<Caregiver> listOnDuty() {
        List<Caregiver> caregivers = caregiverRepository.findAll(
                Specification.where((root, query, cb) -> cb.equal(root.get("status"), 1)));
        fillElderCounts(caregivers);
        return caregivers;
    }

    @Override
    public Caregiver getById(Long id) {
        Caregiver caregiver = caregiverRepository.findById(id)
                .orElseThrow(() -> new BusinessException(404, "护工不存在"));
        fillElderCounts(List.of(caregiver));
        return caregiver;
    }

    @Override
    @Transactional
    public Caregiver create(Caregiver caregiver) {
        caregiver.setId(null);
        if (caregiver.getStatus() == null) {
            caregiver.setStatus(1);
        }
        Caregiver saved = caregiverRepository.save(caregiver);
        saved.setElderCount(0L);
        return saved;
    }

    @Override
    @Transactional
    public Caregiver update(Long id, Caregiver caregiver) {
        Caregiver existing = getById(id);
        existing.setName(caregiver.getName());
        existing.setPhone(caregiver.getPhone());
        existing.setIdCard(caregiver.getIdCard());
        if (caregiver.getGender() != null) {
            existing.setGender(caregiver.getGender());
        }
        existing.setAge(caregiver.getAge());
        existing.setLevel(caregiver.getLevel());
        existing.setSpecialty(caregiver.getSpecialty());
        existing.setHireDate(caregiver.getHireDate());
        if (caregiver.getStatus() != null) {
            existing.setStatus(caregiver.getStatus());
        }
        Caregiver saved = caregiverRepository.save(existing);
        fillElderCounts(List.of(saved));
        return saved;
    }

    @Override
    @Transactional
    public void delete(Long id) {
        getById(id);
        if (elderRepository.countByCaregiverId(id) > 0) {
            throw new BusinessException(409, "该护工仍负责老人，不能删除");
        }
        caregiverRepository.deleteById(id);
    }

    private void fillElderCounts(Collection<Caregiver> caregivers) {
        caregivers.forEach(c -> c.setElderCount(elderRepository.countByCaregiverId(c.getId())));
    }
}
