package com.example.demo.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/** 订单扩展对象：订单分页接口返回，含订单明细 */
@Data
@EqualsAndHashCode(callSuper = true)
public class OrdersDto extends Orders {

    private List<OrderDetail> orderDetails;
}
