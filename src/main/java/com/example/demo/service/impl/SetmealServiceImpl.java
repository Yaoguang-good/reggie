package com.example.demo.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.demo.dao.DishDao;
import com.example.demo.dao.SetmealDao;
import com.example.demo.dao.SetmealDishDao;
import com.example.demo.entity.Dish;
import com.example.demo.entity.Setmeal;
import com.example.demo.entity.SetmealDish;
import com.example.demo.entity.SetmealDishDto;
import com.example.demo.service.SetmealService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class SetmealServiceImpl extends ServiceImpl<SetmealDao, Setmeal> implements SetmealService {

    private final SetmealDishDao setmealDishDao;
    private final DishDao dishDao;

    public SetmealServiceImpl(SetmealDishDao setmealDishDao, DishDao dishDao) {
        this.setmealDishDao = setmealDishDao;
        this.dishDao = dishDao;
    }

    @Override
    public List<Setmeal> listForUser(Long categoryId, Integer status) {
        LambdaQueryWrapper<Setmeal> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(categoryId != null, Setmeal::getCategoryId, categoryId)
                .eq(status != null, Setmeal::getStatus, status)
                .orderByDesc(Setmeal::getUpdateTime);
        return list(queryWrapper);
    }

    @Override
    public List<SetmealDishDto> dishList(Long setmealId) {
        LambdaQueryWrapper<SetmealDish> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SetmealDish::getSetmealId, setmealId).orderByAsc(SetmealDish::getSort);
        List<SetmealDish> relations = setmealDishDao.selectList(queryWrapper);
        if (relations.isEmpty()) {
            return Collections.emptyList();
        }
        List<Long> dishIds = relations.stream().map(SetmealDish::getDishId).filter(Objects::nonNull).distinct().toList();
        Map<Long, Dish> dishMap = dishIds.isEmpty() ? Map.of()
                : dishDao.selectBatchIds(dishIds).stream().collect(Collectors.toMap(Dish::getId, d -> d, (a, b) -> a));

        List<SetmealDishDto> result = new ArrayList<>();
        for (SetmealDish relation : relations) {
            SetmealDishDto dto = new SetmealDishDto();
            BeanUtils.copyProperties(relation, dto);
            Dish dish = dishMap.get(relation.getDishId());
            if (dish != null) {
                dto.setImage(dish.getImage());
                dto.setDescription(dish.getDescription());
            }
            result.add(dto);
        }
        return result;
    }
}
