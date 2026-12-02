package cn.gzist.demo.service;

import com.baomidou.mybatisplus.extension.service.IService;
import cn.gzist.demo.entity.Setmeal;
import cn.gzist.demo.entity.SetmealDishDto;

import java.util.List;

public interface SetmealService extends IService<Setmeal> {

    List<Setmeal> listForUser(Long categoryId, Integer status);

    List<SetmealDishDto> dishList(Long setmealId);
}
