package com.example.demo.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class SetmealDishDto extends SetmealDish {

    private String image;
    private String description;
}
