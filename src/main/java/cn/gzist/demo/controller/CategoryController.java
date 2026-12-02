package cn.gzist.demo.controller;

import cn.gzist.demo.common.R;
import cn.gzist.demo.entity.Category;
import cn.gzist.demo.service.CategoryService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/category")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping("/list")
    public R<List<Category>> list(@RequestParam(required = false) Integer type) {
        return R.ok(categoryService.listByType(type));
    }
}
