package cn.gzist.demo.service;

import com.baomidou.mybatisplus.extension.service.IService;
import cn.gzist.demo.entity.OrderDetail;

import java.util.List;

public interface OrderDetailService extends IService<OrderDetail> {

    List<OrderDetail> listByOrderId(Long orderId);
}
