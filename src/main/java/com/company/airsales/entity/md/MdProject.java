package com.company.airsales.entity.md;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.company.airsales.common.entity.BaseEntity;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("md_project")
public class MdProject extends BaseEntity {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private String projectCode;

    private String projectName;

    private Long customerId;

    private Long ownerUserId;

    private String projectAddress;

    private BigDecimal estimatedAmount;

    private Integer projectStatus;

    private LocalDate startDate;

    private LocalDate endDate;

    private String remark;
}
