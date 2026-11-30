package com.example.demo.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** 套餐与商品的关联关系 */
@Data
@TableName("setmeal_dish")
public class SetmealDish {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    private Long setmealId;
    private Long dishId;
    /** 冗余字段：商品名称 */
    private String name;
    /** 冗余字段：商品原价（分） */
    private BigDecimal price;
    private Integer copies;
    private Integer sort;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    @TableField(fill = FieldFill.INSERT)
    private Long createUser;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Long updateUser;
    @TableLogic
    private Integer isDeleted;
}
