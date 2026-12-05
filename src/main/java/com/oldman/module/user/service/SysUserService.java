package com.oldman.module.user.service;

import com.oldman.module.user.entity.SysUser;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface SysUserService {

    Page<SysUser> page(String keyword, Long roleId, Integer status, Pageable pageable);

    List<SysUser> listAll();

    SysUser getById(Long id);

    SysUser create(SysUser user);

    SysUser update(Long id, SysUser user);

    void delete(Long id);

    void resetPassword(Long id, String newPassword);
}
