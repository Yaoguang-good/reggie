package com.example.demo.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.demo.entity.Orders;
import com.example.demo.entity.OrdersDto;

import java.util.List;

public interface OrderService extends IService<Orders> {

    String submit(Orders orders);

    Page<OrdersDto> pageUser(int page, int pageSize);

    List<Orders> listUser();

    void again(Long orderId);
}
