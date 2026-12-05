package com.oldman.module.elder.service.impl;

import com.oldman.common.BusinessException;
import com.oldman.module.caregiver.entity.Caregiver;
import com.oldman.module.caregiver.repository.CaregiverRepository;
import com.oldman.module.elder.entity.Elder;
import com.oldman.module.elder.repository.ElderRepository;
import com.oldman.module.elder.service.ElderService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class ElderServiceImpl implements ElderService {

    private final ElderRepository elderRepository;
    private final CaregiverRepository caregiverRepository;

    public ElderServiceImpl(ElderRepository elderRepository, CaregiverRepository caregiverRepository) {
        this.elderRepository = elderRepository;
        this.caregiverRepository = caregiverRepository;
    }

    @Override
    public Page<Elder> page(String keyword, Long caregiverId, String healthStatus, Integer status, Pageable pageable) {
        Specification<Elder> spec = (root, query, cb) -> {
            List<jakarta.persistence.criteria.Predicate> predicates = new ArrayList<>();
            if (StringUtils.hasText(keyword)) {
                String like = "%" + keyword.trim() + "%";
                predicates.add(cb.or(
                        cb.like(root.get("name"), like),
                        cb.like(root.get("phone"), like),
                        cb.like(root.get("roomNo"), like)));
            }
            if (caregiverId != null) {
                predicates.add(cb.equal(root.get("caregiverId"), caregiverId));
            }
            if (StringUtils.hasText(healthStatus)) {
                predicates.add(cb.equal(root.get("healthStatus"), healthStatus));
            }
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            return cb.and(predicates.toArray(new jakarta.persistence.criteria.Predicate[0]));
        };
        Page<Elder> page = elderRepository.findAll(spec, pageable);
        fillCaregiverNames(page.getContent());
        return page;
    }

    @Override
    public List<Elder> listByCaregiver(Long caregiverId) {
        List<Elder> elders = elderRepository.findByCaregiverId(caregiverId);
        fillCaregiverNames(elders);
        return elders;
    }

    @Override
    public Elder getById(Long id) {
        Elder elder = elderRepository.findById(id)
                .orElseThrow(() -> new BusinessException(404, "老人档案不存在"));
        fillCaregiverNames(List.of(elder));
        return elder;
    }

    @Override
    @Transactional
    public Elder create(Elder elder) {
        elder.setId(null);
        if (elder.getStatus() == null) {
            elder.setStatus(1);
        }
        checkCaregiverExists(elder.getCaregiverId());
        Elder saved = elderRepository.save(elder);
        fillCaregiverNames(List.of(saved));
        return saved;
    }

    @Override
    @Transactional
    public Elder update(Long id, Elder elder) {
        Elder existing = getById(id);
        checkCaregiverExists(elder.getCaregiverId());

        existing.setName(elder.getName());
        if (elder.getGender() != null) {
            existing.setGender(elder.getGender());
        }
        existing.setAge(elder.getAge());
        existing.setPhone(elder.getPhone());
        existing.setIdCard(elder.getIdCard());
        existing.setAddress(elder.getAddress());
        existing.setCaregiverId(elder.getCaregiverId());
        existing.setHealthStatus(elder.getHealthStatus());
        existing.setRoomNo(elder.getRoomNo());
        existing.setCheckInDate(elder.getCheckInDate());
        if (elder.getStatus() != null) {
            existing.setStatus(elder.getStatus());
        }
        Elder saved = elderRepository.save(existing);
        fillCaregiverNames(List.of(saved));
        return saved;
    }

    @Override
    @Transactional
    public void delete(Long id) {
        getById(id);
        elderRepository.deleteById(id);
    }

    private void checkCaregiverExists(Long caregiverId) {
        if (caregiverId != null && !caregiverRepository.existsById(caregiverId)) {
            throw new BusinessException(400, "责任护工不存在");
        }
    }

    private void fillCaregiverNames(Collection<Elder> elders) {
        List<Long> ids = elders.stream().map(Elder::getCaregiverId).filter(Objects::nonNull).distinct().toList();
        if (ids.isEmpty()) {
            return;
        }
        Map<Long, Caregiver> caregivers = caregiverRepository.findAllById(ids).stream()
                .collect(Collectors.toMap(Caregiver::getId, Function.identity()));
        elders.forEach(elder -> elder.setCaregiverName(
                caregivers.get(elder.getCaregiverId()) == null
                        ? null : caregivers.get(elder.getCaregiverId()).getName()));
    }
}
