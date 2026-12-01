package com.example.demo.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
public class OrdersDto extends Orders {

    private List<OrderDetail> orderDetails;
}
