package cn.gzist.demo.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import cn.gzist.demo.entity.Orders;
import cn.gzist.demo.entity.OrdersDto;

import java.util.List;

public interface OrderService extends IService<Orders> {

    String submit(Orders orders);

    Page<OrdersDto> pageUser(int page, int pageSize);

    List<Orders> listUser();

    void again(Long orderId);
}
