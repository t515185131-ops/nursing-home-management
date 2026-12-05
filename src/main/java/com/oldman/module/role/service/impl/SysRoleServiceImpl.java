package com.oldman.module.role.service.impl;

import com.oldman.common.BusinessException;
import com.oldman.module.role.entity.SysRole;
import com.oldman.module.role.repository.SysRoleRepository;
import com.oldman.module.role.service.SysRoleService;
import com.oldman.module.user.repository.SysUserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Objects;

@Service
@Transactional(readOnly = true)
public class SysRoleServiceImpl implements SysRoleService {

    private final SysRoleRepository roleRepository;
    private final SysUserRepository userRepository;

    public SysRoleServiceImpl(SysRoleRepository roleRepository, SysUserRepository userRepository) {
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
    }

    @Override
    public Page<SysRole> page(String keyword, Integer status, Pageable pageable) {
        Specification<SysRole> spec = (root, query, cb) -> {
            List<jakarta.persistence.criteria.Predicate> predicates = new java.util.ArrayList<>();
            if (StringUtils.hasText(keyword)) {
                String like = "%" + keyword.trim() + "%";
                predicates.add(cb.or(cb.like(root.get("roleName"), like), cb.like(root.get("roleCode"), like)));
            }
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            return cb.and(predicates.toArray(new jakarta.persistence.criteria.Predicate[0]));
        };
        return roleRepository.findAll(spec, pageable);
    }

    @Override
    public List<SysRole> listEnabled() {
        return roleRepository.findAll(Specification.where(
                (root, query, cb) -> cb.equal(root.get("status"), 1)));
    }

    @Override
    public SysRole getById(Long id) {
        return roleRepository.findById(id)
                .orElseThrow(() -> new BusinessException(404, "角色不存在"));
    }

    @Override
    @Transactional
    public SysRole create(SysRole role) {
        role.setId(null);
        if (role.getStatus() == null) {
            role.setStatus(1);
        }
        checkCodeUnique(role.getRoleCode(), null);
        return roleRepository.save(role);
    }

    @Override
    @Transactional
    public SysRole update(Long id, SysRole role) {
        SysRole existing = getById(id);
        checkCodeUnique(role.getRoleCode(), id);
        existing.setRoleName(role.getRoleName());
        existing.setRoleCode(role.getRoleCode());
        existing.setDescription(role.getDescription());
        if (role.getStatus() != null) {
            existing.setStatus(role.getStatus());
        }
        return roleRepository.save(existing);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        getById(id);
        if (userRepository.countByRoleId(id) > 0) {
            throw new BusinessException(409, "该角色下仍有用户，不能删除");
        }
        roleRepository.deleteById(id);
    }

    private void checkCodeUnique(String roleCode, Long excludeId) {
        roleRepository.findByRoleCode(roleCode).ifPresent(found -> {
            if (!Objects.equals(found.getId(), excludeId)) {
                throw new BusinessException(409, "角色编码已存在：" + roleCode);
            }
        });
    }
}
