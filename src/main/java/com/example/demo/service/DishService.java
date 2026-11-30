package com.example.demo.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.demo.entity.Dish;
import com.example.demo.entity.DishDto;

import java.util.List;

public interface DishService extends IService<Dish> {

    List<DishDto> listForUser(Long categoryId, Integer status);
}
