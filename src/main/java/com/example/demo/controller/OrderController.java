package com.example.demo.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo.common.R;
import com.example.demo.entity.Orders;
import com.example.demo.entity.OrdersDto;
import com.example.demo.service.OrderService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/order")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping("/userPage")
    public R<Page<OrdersDto>> userPage(@RequestParam int page, @RequestParam int pageSize) {
        return R.ok(orderService.pageUser(page, pageSize));
    }

    @GetMapping("/list")
    public R<List<Orders>> list() {
        return R.ok(orderService.listUser());
    }

    @PostMapping("/submit")
    public R<String> submit(@RequestBody Orders orders) {
        return R.ok(orderService.submit(orders));
    }

    @PostMapping("/again")
    public R<String> again(@RequestBody Orders orders) {
        orderService.again(orders.getId());
        return R.ok("已加入购物车");
    }
}
