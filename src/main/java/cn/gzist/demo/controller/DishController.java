package cn.gzist.demo.controller;

import cn.gzist.demo.common.R;
import cn.gzist.demo.entity.DishDto;
import cn.gzist.demo.service.DishService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/dish")
public class DishController {

    private final DishService dishService;

    public DishController(DishService dishService) {
        this.dishService = dishService;
    }

    @GetMapping("/list")
    public R<List<DishDto>> list(@RequestParam(required = false) Long categoryId,
                                 @RequestParam(required = false) Integer status) {
        return R.ok(dishService.listForUser(categoryId, status));
    }
}
