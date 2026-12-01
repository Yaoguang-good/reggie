package com.example.demo.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.demo.common.BaseContext;
import com.example.demo.common.CustomException;
import com.example.demo.common.PriceUtils;
import com.example.demo.dao.DishDao;
import com.example.demo.dao.OrderDao;
import com.example.demo.dao.SetmealDao;
import com.example.demo.entity.AddressBook;
import com.example.demo.entity.Dish;
import com.example.demo.entity.OrderDetail;
import com.example.demo.entity.Orders;
import com.example.demo.entity.OrdersDto;
import com.example.demo.entity.Setmeal;
import com.example.demo.entity.ShoppingCart;
import com.example.demo.service.AddressBookService;
import com.example.demo.service.OrderDetailService;
import com.example.demo.service.OrderService;
import com.example.demo.service.ShoppingCartService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
public class OrderServiceImpl extends ServiceImpl<OrderDao, Orders> implements OrderService {

    private final OrderDetailService orderDetailService;
    private final ShoppingCartService shoppingCartService;
    private final AddressBookService addressBookService;
    private final DishDao dishDao;
    private final SetmealDao setmealDao;

    public OrderServiceImpl(OrderDetailService orderDetailService,
                            ShoppingCartService shoppingCartService,
                            AddressBookService addressBookService,
                            DishDao dishDao,
                            SetmealDao setmealDao) {
        this.orderDetailService = orderDetailService;
        this.shoppingCartService = shoppingCartService;
        this.addressBookService = addressBookService;
        this.dishDao = dishDao;
        this.setmealDao = setmealDao;
    }

    /** 下单金额以数据库现价为准，禁止使用购物车中可能被篡改的价格；库价单位为分，订单金额单位为元 */
    private BigDecimal realPrice(ShoppingCart cartItem) {
        if (cartItem.getDishId() != null) {
            Dish dish = dishDao.selectById(cartItem.getDishId());
            if (dish == null || dish.getPrice() == null) {
                throw new CustomException("购物车中的菜品已失效，请重新添加");
            }
            return PriceUtils.toYuan(dish.getPrice());
        }
        if (cartItem.getSetmealId() != null) {
            Setmeal setmeal = setmealDao.selectById(cartItem.getSetmealId());
            if (setmeal == null || setmeal.getPrice() == null) {
                throw new CustomException("购物车中的套餐已失效，请重新添加");
            }
            return PriceUtils.toYuan(setmeal.getPrice());
        }
        throw new CustomException("购物车中的商品数据异常");
    }

    private Long currentUserId() {
        Long id = BaseContext.getCurrentId();
        if (id == null) {
            throw new CustomException("NOTLOGIN");
        }
        return id;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String submit(Orders orders) {
        Long userId = currentUserId();
        List<ShoppingCart> cartItems = shoppingCartService.listCurrent();
        if (cartItems == null || cartItems.isEmpty()) {
            throw new CustomException("购物车中没有商品");
        }

        AddressBook addressBook = orders.getAddressBookId() == null ? null
                : addressBookService.getOwnById(orders.getAddressBookId());
        if (addressBook == null) {
            throw new CustomException("没有找到收货地址");
        }

        long orderId = IdWorker.getId();
        orders.setId(orderId);
        orders.setNumber(String.valueOf(orderId));
        orders.setStatus(2);
        orders.setUserId(userId);
        LocalDateTime now = LocalDateTime.now();
        orders.setOrderTime(now);
        orders.setCheckoutTime(now);
        if (orders.getPayMethod() == null) {
            orders.setPayMethod(1);
        }
        orders.setPhone(addressBook.getPhone());
        orders.setConsignee(addressBook.getConsignee());
        orders.setUserName(addressBook.getConsignee());
        orders.setAddress(joinAddress(addressBook));

        BigDecimal amount = BigDecimal.ZERO;
        List<OrderDetail> details = new ArrayList<>();
        for (ShoppingCart cartItem : cartItems) {
            BigDecimal itemAmount = realPrice(cartItem);
            int number = cartItem.getNumber() == null ? 1 : cartItem.getNumber();
            amount = amount.add(itemAmount.multiply(BigDecimal.valueOf(number)));

            OrderDetail detail = new OrderDetail();
            detail.setId(IdWorker.getId());
            detail.setOrderId(orderId);
            detail.setName(cartItem.getName());
            detail.setImage(cartItem.getImage());
            detail.setDishId(cartItem.getDishId());
            detail.setSetmealId(cartItem.getSetmealId());
            detail.setDishFlavor(cartItem.getDishFlavor());
            detail.setNumber(number);
            detail.setAmount(itemAmount);
            details.add(detail);
        }
        orders.setAmount(amount);

        save(orders);
        orderDetailService.saveBatch(details);
        shoppingCartService.clean();
        return orders.getId().toString();
    }

    private String joinAddress(AddressBook addressBook) {
        StringBuilder builder = new StringBuilder();
        append(builder, addressBook.getProvinceName());
        append(builder, addressBook.getCityName());
        append(builder, addressBook.getDistrictName());
        append(builder, addressBook.getDetail());
        return builder.toString();
    }

    private void append(StringBuilder builder, String value) {
        if (value != null && !value.isBlank()) {
            builder.append(value);
        }
    }

    @Override
    public Page<OrdersDto> pageUser(int page, int pageSize) {
        LambdaQueryWrapper<Orders> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Orders::getUserId, currentUserId())
                .orderByDesc(Orders::getCheckoutTime);
        return convertPage(page(new Page<>(page, pageSize), wrapper));
    }

    @Override
    public List<Orders> listUser() {
        LambdaQueryWrapper<Orders> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Orders::getUserId, currentUserId()).orderByDesc(Orders::getOrderTime);
        return list(wrapper);
    }

    private Page<OrdersDto> convertPage(Page<Orders> orderPage) {
        Page<OrdersDto> dtoPage = new Page<>(orderPage.getCurrent(), orderPage.getSize(), orderPage.getTotal());
        List<OrdersDto> records = new ArrayList<>();
        for (Orders order : orderPage.getRecords()) {
            OrdersDto dto = new OrdersDto();
            BeanUtils.copyProperties(order, dto);
            dto.setOrderDetails(orderDetailService.listByOrderId(order.getId()));
            records.add(dto);
        }
        dtoPage.setRecords(records);
        return dtoPage;
    }

    private List<OrderDetail> details(Long orderId) {
        if (orderId == null) {
            return Collections.emptyList();
        }
        return orderDetailService.listByOrderId(orderId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void again(Long orderId) {
        if (orderId == null) {
            throw new CustomException("找不到该订单");
        }
        Orders order = getById(orderId);
        if (order == null || !currentUserId().equals(order.getUserId())) {
            throw new CustomException("找不到该订单");
        }
        List<OrderDetail> orderDetails = details(orderId);
        if (orderDetails.isEmpty()) {
            throw new CustomException("找不到该订单");
        }
        List<ShoppingCart> items = new ArrayList<>();
        for (OrderDetail detail : orderDetails) {
            ShoppingCart item = new ShoppingCart();
            item.setId(IdWorker.getId());
            item.setUserId(currentUserId());
            item.setName(detail.getName());
            item.setImage(detail.getImage());
            item.setDishId(detail.getDishId());
            item.setSetmealId(detail.getSetmealId());
            item.setDishFlavor(detail.getDishFlavor());
            item.setNumber(detail.getNumber() == null ? 1 : detail.getNumber());
            item.setAmount(detail.getAmount());
            items.add(item);
        }
        shoppingCartService.saveBatch(items);
    }
}
