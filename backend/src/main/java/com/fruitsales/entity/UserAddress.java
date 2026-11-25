package com.fruitsales.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.util.Date;

@Data
public class UserAddress {
    private Integer id;
    private Integer userId;
    private String contactName;
    private String phone;
    private String province;
    private String city;
    private String district;
    private String detailAddress;
    /** 0否 1是 */
    private Integer isDefault;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;
}
