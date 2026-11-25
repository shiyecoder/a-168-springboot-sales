package com.fruitsales.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

@Data
public class ProductQuestion {

    private Integer id;
    private Integer productId;
    private Integer userId;
    private String content;
    private String replyContent;
    private Integer replyUserId;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date replyTime;

    /** 状态：0待回复 1已回复 */
    private Integer status;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /** 非数据库字段，关联查询获取 */
    private String userName;
    private String replyUserName;
}
