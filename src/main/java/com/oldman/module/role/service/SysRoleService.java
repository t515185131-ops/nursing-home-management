package com.oldman.module.role.service;

import com.oldman.module.role.entity.SysRole;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface SysRoleService {

    Page<SysRole> page(String keyword, Integer status, Pageable pageable);

    List<SysRole> listEnabled();

    SysRole getById(Long id);

    SysRole create(SysRole role);

    SysRole update(Long id, SysRole role);

    void delete(Long id);
}
