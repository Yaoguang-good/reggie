package com.example.demo.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

/** 套餐明细展示对象：在关联表基础上补充商品图片与描述 */
@Data
@EqualsAndHashCode(callSuper = true)
public class SetmealDishDto extends SetmealDish {

    private String image;
    private String description;
}
