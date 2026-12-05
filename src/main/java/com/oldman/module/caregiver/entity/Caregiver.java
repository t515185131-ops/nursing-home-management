package com.oldman.module.caregiver.entity;

import com.oldman.common.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@Entity
@Table(name = "caregiver")
public class Caregiver extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "护工姓名不能为空")
    @Size(max = 50, message = "护工姓名不能超过50个字符")
    @Column(nullable = false, length = 50)
    private String name;

    @NotBlank(message = "手机号不能为空")
    @Size(max = 20, message = "手机号不能超过20个字符")
    @Column(length = 20)
    private String phone;

    @Size(max = 30, message = "身份证号不能超过30个字符")
    @Column(name = "id_card", length = 30)
    private String idCard;

    /** 0-女 1-男 */
    @Column(nullable = false)
    private Integer gender = 0;

    @Min(value = 18, message = "年龄不能小于18岁")
    @Max(value = 80, message = "年龄不能大于80岁")
    private Integer age;

    @Size(max = 20, message = "护理等级不能超过20个字符")
    @Column(length = 20)
    private String level;

    @Size(max = 200, message = "擅长领域不能超过200个字符")
    @Column(length = 200)
    private String specialty;

    /** 1-在岗 0-离岗 */
    @Column(nullable = false)
    private Integer status = 1;

    @Column(name = "hire_date")
    private LocalDate hireDate;

    @Transient
    private Long elderCount;
}
