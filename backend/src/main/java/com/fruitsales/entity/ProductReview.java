package com.fruitsales.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

@Data
public class ProductReview {

    private Integer id;
    private Integer productId;
    private Integer userId;
    private Integer orderId;
    /** 评分 1-5 */
    private Integer rating;
    private String content;
    /** 图片路径，多张以逗号分隔 */
    private String images;
    /** 是否匿名：0否 1是 */
    private Integer isAnonymous;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /** 非数据库字段，关联查询获取 */
    private String userName;
    private String userAvatar;
}
