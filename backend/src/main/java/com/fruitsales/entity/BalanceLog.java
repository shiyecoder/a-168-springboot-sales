package com.fruitsales.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 余额流水实体类
 * 对应数据库 balance_log 表，记录用户余额的每一次变动
 */
@Data
public class BalanceLog {

    /** 流水ID，主键自增 */
    private Integer id;

    /** 用户ID */
    private Integer userId;

    /** 类型：1-充值，2-消费，3-退款 */
    private Integer type;

    /** 变动金额 */
    private BigDecimal amount;

    /** 变动后余额 */
    private BigDecimal balance;

    /** 关联订单号 */
    private String orderNo;

    /** 备注 */
    private String remark;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /** 用户名（非数据库字段，关联查询获取） */
    private String username;
}
