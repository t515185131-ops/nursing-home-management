package com.oldman.module.elder.entity;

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
@Table(name = "elder")
public class Elder extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "老人姓名不能为空")
    @Size(max = 50, message = "姓名不能超过50个字符")
    @Column(nullable = false, length = 50)
    private String name;

    /** 0-女 1-男 */
    @Column(nullable = false)
    private Integer gender = 0;

    @Min(value = 0, message = "年龄不能小于0")
    @Max(value = 120, message = "年龄不能大于120")
    private Integer age;

    @Size(max = 20, message = "手机号不能超过20个字符")
    @Column(length = 20)
    private String phone;

    @Size(max = 30, message = "身份证号不能超过30个字符")
    @Column(name = "id_card", length = 30)
    private String idCard;

    @Size(max = 200, message = "地址不能超过200个字符")
    @Column(length = 200)
    private String address;

    @Column(name = "caregiver_id")
    private Long caregiverId;

    @Size(max = 50, message = "健康状况描述不能超过50个字符")
    @Column(name = "health_status", length = 50)
    private String healthStatus;

    @Size(max = 30, message = "房间号不能超过30个字符")
    @Column(name = "room_no", length = 30)
    private String roomNo;

    @Column(name = "check_in_date")
    private LocalDate checkInDate;

    /** 1-在院 0-出院 */
    @Column(nullable = false)
    private Integer status = 1;

    @Transient
    private String caregiverName;
}
