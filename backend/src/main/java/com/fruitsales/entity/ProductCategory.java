package com.fruitsales.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

/**
 * 商品分类实体类
 * 对应数据库 product_category 表，存储水果蔬菜的分类信息
 */
@Data
public class ProductCategory {

    /** 分类ID，主键自增 */
    private Integer id;

    /** 分类名称（如：水果、蔬菜、干果等） */
    private String categoryName;

    /** 分类描述 */
    private String description;

    /** 排序号 */
    private Integer sortOrder;

    /** 状态：0-禁用，1-启用 */
    private Integer status;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;
}
