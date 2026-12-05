package com.oldman.module.user.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.oldman.common.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "sys_user")
public class SysUser extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "用户名不能为空")
    @Size(max = 50, message = "用户名不能超过50个字符")
    @Column(nullable = false, unique = true, length = 50)
    private String username;

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @Column(nullable = false, length = 100)
    private String password;

    @Size(max = 50, message = "姓名不能超过50个字符")
    @Column(length = 50)
    private String realName;

    @Size(max = 20, message = "手机号不能超过20个字符")
    @Column(length = 20)
    private String phone;

    @Size(max = 100, message = "邮箱不能超过100个字符")
    @Column(length = 100)
    private String email;

    @Column(name = "role_id")
    private Long roleId;

    @Column(nullable = false)
    private Integer status = 1;

    @Transient
    private String roleName;
}
