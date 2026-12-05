package com.oldman.module.user.service.impl;

import com.oldman.common.BusinessException;
import com.oldman.module.role.entity.SysRole;
import com.oldman.module.role.repository.SysRoleRepository;
import com.oldman.module.user.entity.SysUser;
import com.oldman.module.user.repository.SysUserRepository;
import com.oldman.module.user.service.SysUserService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.crypto.password.PasswordEncoder;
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
public class SysUserServiceImpl implements SysUserService {

    private final SysUserRepository userRepository;
    private final SysRoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public SysUserServiceImpl(SysUserRepository userRepository,
                              SysRoleRepository roleRepository,
                              PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public Page<SysUser> page(String keyword, Long roleId, Integer status, Pageable pageable) {
        Specification<SysUser> spec = (root, query, cb) -> {
            List<jakarta.persistence.criteria.Predicate> predicates = new ArrayList<>();
            if (StringUtils.hasText(keyword)) {
                String like = "%" + keyword.trim() + "%";
                predicates.add(cb.or(
                        cb.like(root.get("username"), like),
                        cb.like(root.get("realName"), like),
                        cb.like(root.get("phone"), like)));
            }
            if (roleId != null) {
                predicates.add(cb.equal(root.get("roleId"), roleId));
            }
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            return cb.and(predicates.toArray(new jakarta.persistence.criteria.Predicate[0]));
        };
        Page<SysUser> page = userRepository.findAll(spec, pageable);
        fillRoleNames(page.getContent());
        return page;
    }

    @Override
    public List<SysUser> listAll() {
        List<SysUser> users = userRepository.findAll();
        fillRoleNames(users);
        return users;
    }

    @Override
    public SysUser getById(Long id) {
        SysUser user = userRepository.findById(id)
                .orElseThrow(() -> new BusinessException(404, "用户不存在"));
        fillRoleNames(List.of(user));
        return user;
    }

    @Override
    @Transactional
    public SysUser create(SysUser user) {
        user.setId(null);
        if (!StringUtils.hasText(user.getPassword())) {
            throw new BusinessException(400, "密码不能为空");
        }
        checkUsernameUnique(user.getUsername(), null);
        checkRoleExists(user.getRoleId());
        if (user.getStatus() == null) {
            user.setStatus(1);
        }
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        SysUser saved = userRepository.save(user);
        fillRoleNames(List.of(saved));
        return saved;
    }

    @Override
    @Transactional
    public SysUser update(Long id, SysUser user) {
        SysUser existing = getById(id);
        checkUsernameUnique(user.getUsername(), id);
        checkRoleExists(user.getRoleId());

        existing.setUsername(user.getUsername());
        existing.setRealName(user.getRealName());
        existing.setPhone(user.getPhone());
        existing.setEmail(user.getEmail());
        existing.setRoleId(user.getRoleId());
        if (user.getStatus() != null) {
            existing.setStatus(user.getStatus());
        }
        if (StringUtils.hasText(user.getPassword())) {
            existing.setPassword(passwordEncoder.encode(user.getPassword()));
        }
        SysUser saved = userRepository.save(existing);
        fillRoleNames(List.of(saved));
        return saved;
    }

    @Override
    @Transactional
    public void delete(Long id) {
        getById(id);
        userRepository.deleteById(id);
    }

    @Override
    @Transactional
    public void resetPassword(Long id, String newPassword) {
        if (!StringUtils.hasText(newPassword)) {
            throw new BusinessException(400, "新密码不能为空");
        }
        SysUser user = getById(id);
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

    private void checkUsernameUnique(String username, Long excludeId) {
        userRepository.findByUsername(username).ifPresent(found -> {
            if (!Objects.equals(found.getId(), excludeId)) {
                throw new BusinessException(409, "用户名已存在：" + username);
            }
        });
    }

    private void checkRoleExists(Long roleId) {
        if (roleId != null && !roleRepository.existsById(roleId)) {
            throw new BusinessException(400, "关联角色不存在");
        }
    }

    private void fillRoleNames(Collection<SysUser> users) {
        List<Long> roleIds = users.stream().map(SysUser::getRoleId).filter(Objects::nonNull).distinct().toList();
        if (roleIds.isEmpty()) {
            return;
        }
        Map<Long, SysRole> roles = roleRepository.findAllById(roleIds).stream()
                .collect(Collectors.toMap(SysRole::getId, Function.identity()));
        users.forEach(user -> user.setRoleName(
                roles.get(user.getRoleId()) == null ? null : roles.get(user.getRoleId()).getRoleName()));
    }
}
