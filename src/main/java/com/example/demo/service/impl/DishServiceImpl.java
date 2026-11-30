package com.example.demo.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.demo.dao.DishDao;
import com.example.demo.dao.DishFlavorDao;
import com.example.demo.entity.Category;
import com.example.demo.entity.Dish;
import com.example.demo.entity.DishDto;
import com.example.demo.entity.DishFlavor;
import com.example.demo.service.CategoryService;
import com.example.demo.service.DishService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class DishServiceImpl extends ServiceImpl<DishDao, Dish> implements DishService {

    private final DishFlavorDao dishFlavorDao;
    private final CategoryService categoryService;

    public DishServiceImpl(DishFlavorDao dishFlavorDao, CategoryService categoryService) {
        this.dishFlavorDao = dishFlavorDao;
        this.categoryService = categoryService;
    }

    @Override
    public List<DishDto> listForUser(Long categoryId, Integer status) {
        LambdaQueryWrapper<Dish> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(categoryId != null, Dish::getCategoryId, categoryId)
                .eq(Dish::getStatus, 1)
                .orderByAsc(Dish::getSort)
                .orderByDesc(Dish::getUpdateTime);
        return convert(list(queryWrapper));
    }

    private List<DishDto> convert(List<Dish> dishes) {
        if (dishes == null || dishes.isEmpty()) {
            return Collections.emptyList();
        }
        List<Long> dishIds = dishes.stream().map(Dish::getId).toList();
        List<Long> categoryIds = dishes.stream().map(Dish::getCategoryId).filter(java.util.Objects::nonNull).distinct().toList();

        Map<Long, String> categoryNames = categoryIds.isEmpty() ? Map.of()
                : categoryService.listByIds(categoryIds).stream()
                .collect(Collectors.toMap(Category::getId, Category::getName, (a, b) -> a));

        LambdaQueryWrapper<DishFlavor> flavorWrapper = new LambdaQueryWrapper<>();
        flavorWrapper.in(DishFlavor::getDishId, dishIds);
        Map<Long, List<DishFlavor>> flavorMap = dishFlavorDao.selectList(flavorWrapper).stream()
                .collect(Collectors.groupingBy(DishFlavor::getDishId));

        List<DishDto> result = new ArrayList<>(dishes.size());
        for (Dish dish : dishes) {
            DishDto dto = new DishDto();
            BeanUtils.copyProperties(dish, dto);
            dto.setCategoryName(categoryNames.get(dish.getCategoryId()));
            dto.setFlavors(flavorMap.getOrDefault(dish.getId(), List.of()));
            result.add(dto);
        }
        return result;
    }
}
