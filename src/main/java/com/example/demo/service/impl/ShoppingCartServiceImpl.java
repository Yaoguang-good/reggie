package com.example.demo.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.demo.common.BaseContext;
import com.example.demo.common.CustomException;
import com.example.demo.common.PriceUtils;
import com.example.demo.dao.DishDao;
import com.example.demo.dao.SetmealDao;
import com.example.demo.dao.ShoppingCartDao;
import com.example.demo.entity.Dish;
import com.example.demo.entity.Setmeal;
import com.example.demo.entity.ShoppingCart;
import com.example.demo.service.ShoppingCartService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class ShoppingCartServiceImpl extends ServiceImpl<ShoppingCartDao, ShoppingCart> implements ShoppingCartService {

    private final DishDao dishDao;
    private final SetmealDao setmealDao;

    public ShoppingCartServiceImpl(DishDao dishDao, SetmealDao setmealDao) {
        this.dishDao = dishDao;
        this.setmealDao = setmealDao;
    }

    /** 价格以数据库为准，避免前端传入任意金额；库价单位为分，购物车金额单位为元 */
    private BigDecimal realPrice(ShoppingCart item) {
        if (item.getDishId() != null) {
            Dish dish = dishDao.selectById(item.getDishId());
            return dish == null ? null : PriceUtils.toYuan(dish.getPrice());
        }
        if (item.getSetmealId() != null) {
            Setmeal setmeal = setmealDao.selectById(item.getSetmealId());
            return setmeal == null ? null : PriceUtils.toYuan(setmeal.getPrice());
        }
        return null;
    }

    private Long currentUserId() {
        Long id = BaseContext.getCurrentId();
        if (id == null) {
            throw new CustomException("NOTLOGIN");
        }
        return id;
    }

    private LambdaQueryWrapper<ShoppingCart> itemQuery(ShoppingCart item) {
        LambdaQueryWrapper<ShoppingCart> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ShoppingCart::getUserId, currentUserId());
        if (item.getDishId() != null) {
            wrapper.eq(ShoppingCart::getDishId, item.getDishId());
        } else {
            wrapper.isNull(ShoppingCart::getDishId);
        }
        if (item.getSetmealId() != null) {
            wrapper.eq(ShoppingCart::getSetmealId, item.getSetmealId());
        } else {
            wrapper.isNull(ShoppingCart::getSetmealId);
        }
        if (item.getDishFlavor() != null && !item.getDishFlavor().isBlank()) {
            wrapper.eq(ShoppingCart::getDishFlavor, item.getDishFlavor());
        } else {
            wrapper.isNull(ShoppingCart::getDishFlavor);
        }
        return wrapper;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ShoppingCart add(ShoppingCart shoppingCart) {
        shoppingCart.setUserId(currentUserId());
        BigDecimal price = realPrice(shoppingCart);
        if (price != null) {
            shoppingCart.setAmount(price);
        }
        ShoppingCart exist = getOne(itemQuery(shoppingCart), false);
        if (exist != null) {
            exist.setNumber((exist.getNumber() == null ? 0 : exist.getNumber()) + 1);
            if (price != null) {
                exist.setAmount(price);
            }
            updateById(exist);
            return exist;
        }
        shoppingCart.setId(IdWorker.getId());
        if (shoppingCart.getNumber() == null) {
            shoppingCart.setNumber(1);
        }
        save(shoppingCart);
        return shoppingCart;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ShoppingCart sub(ShoppingCart shoppingCart) {
        shoppingCart.setUserId(currentUserId());
        ShoppingCart exist = getOne(itemQuery(shoppingCart), false);
        if (exist == null) {
            return null;
        }
        int number = (exist.getNumber() == null ? 0 : exist.getNumber()) - 1;
        if (number <= 0) {
            removeById(exist.getId());
            exist.setNumber(0);
            return exist;
        }
        exist.setNumber(number);
        updateById(exist);
        return exist;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<ShoppingCart> listCurrent() {
        LambdaQueryWrapper<ShoppingCart> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ShoppingCart::getUserId, currentUserId())
                .orderByAsc(ShoppingCart::getCreateTime);
        List<ShoppingCart> items = list(wrapper);
        for (ShoppingCart item : items) {
            BigDecimal price = realPrice(item);
            // 修正历史遗留的错误金额，保证展示与下单都以数据库现价为准
            if (price != null && (item.getAmount() == null || item.getAmount().compareTo(price) != 0)) {
                item.setAmount(price);
                updateById(item);
            }
        }
        return items;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void clean() {
        LambdaQueryWrapper<ShoppingCart> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ShoppingCart::getUserId, currentUserId());
        remove(wrapper);
    }
}
