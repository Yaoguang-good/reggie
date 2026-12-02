package cn.gzist.demo.service;

import com.baomidou.mybatisplus.extension.service.IService;
import cn.gzist.demo.entity.Dish;
import cn.gzist.demo.entity.DishDto;

import java.util.List;

public interface DishService extends IService<Dish> {

    List<DishDto> listForUser(Long categoryId, Integer status);
}
