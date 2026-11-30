package com.example.demo.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.demo.entity.Setmeal;
import com.example.demo.entity.SetmealDishDto;

import java.util.List;

public interface SetmealService extends IService<Setmeal> {

    List<Setmeal> listForUser(Long categoryId, Integer status);

    List<SetmealDishDto> dishList(Long setmealId);
}
