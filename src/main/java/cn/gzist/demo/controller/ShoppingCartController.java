package cn.gzist.demo.controller;

import cn.gzist.demo.common.R;
import cn.gzist.demo.entity.ShoppingCart;
import cn.gzist.demo.service.ShoppingCartService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/shoppingCart")
public class ShoppingCartController {

    private final ShoppingCartService shoppingCartService;

    public ShoppingCartController(ShoppingCartService shoppingCartService) {
        this.shoppingCartService = shoppingCartService;
    }

    @PostMapping("/add")
    public R<ShoppingCart> add(@RequestBody ShoppingCart shoppingCart) {
        return R.ok(shoppingCartService.add(shoppingCart));
    }

    @PostMapping("/sub")
    public R<ShoppingCart> sub(@RequestBody ShoppingCart shoppingCart) {
        return R.ok(shoppingCartService.sub(shoppingCart));
    }

    @GetMapping("/list")
    public R<List<ShoppingCart>> list() {
        return R.ok(shoppingCartService.listCurrent());
    }

    @DeleteMapping("/clean")
    public R<String> clean() {
        shoppingCartService.clean();
        return R.ok("清空成功");
    }
}
