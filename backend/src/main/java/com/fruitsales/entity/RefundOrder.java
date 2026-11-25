package com.fruitsales.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
public class RefundOrder {

    private Integer id;
    private String refundNo;
    private Integer orderId;
    private Integer userId;
    /** 1仅退款 2退货退款 */
    private Integer type;
    private String reason;
    private String description;
    private BigDecimal amount;
    /** 0待审批 1商家同意 2商家拒绝 3退款完成 4管理员介入 5已关闭 */
    private Integer status;
    private String rejectReason;
    private Integer handlerId;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    private String userName;
    private String orderNo;
    private String handlerName;
}
