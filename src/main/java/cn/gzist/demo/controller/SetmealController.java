package cn.gzist.demo.controller;

import cn.gzist.demo.common.R;
import cn.gzist.demo.entity.Setmeal;
import cn.gzist.demo.entity.SetmealDishDto;
import cn.gzist.demo.service.SetmealService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/setmeal")
public class SetmealController {

    private final SetmealService setmealService;

    public SetmealController(SetmealService setmealService) {
        this.setmealService = setmealService;
    }

    @GetMapping("/list")
    public R<List<Setmeal>> list(@RequestParam(required = false) Long categoryId,
                                 @RequestParam(required = false) Integer status) {
        return R.ok(setmealService.listForUser(categoryId, status));
    }

    @GetMapping("/dish/{id}")
    public R<List<SetmealDishDto>> dishList(@PathVariable Long id) {
        return R.ok(setmealService.dishList(id));
    }
}
