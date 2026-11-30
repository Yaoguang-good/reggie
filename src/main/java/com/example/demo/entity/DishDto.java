package com.example.demo.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/** 菜品扩展对象：分页/详情接口返回，含规格列表与分类名称 */
@Data
@EqualsAndHashCode(callSuper = true)
public class DishDto extends Dish {

    private List<DishFlavor> flavors;
    private String categoryName;
    private Integer copies;
}
