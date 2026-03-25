package com.company.airsales.entity.md;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.company.airsales.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("md_customer")
public class MdCustomer extends BaseEntity {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private String customerCode;

    private String customerName;

    private String customerShortName;

    private String contactName;

    private String contactMobile;

    private String province;

    private String city;

    private String address;

    private Long ownerUserId;

    private Integer status;

    private String remark;
}
