package cn.gzist.demo.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import cn.gzist.demo.common.BaseContext;
import cn.gzist.demo.common.CustomException;
import cn.gzist.demo.common.PriceUtils;
import cn.gzist.demo.dao.DishDao;
import cn.gzist.demo.dao.SetmealDao;
import cn.gzist.demo.dao.ShoppingCartDao;
import cn.gzist.demo.entity.Dish;
import cn.gzist.demo.entity.Setmeal;
import cn.gzist.demo.entity.ShoppingCart;
import cn.gzist.demo.service.ShoppingCartService;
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
        if (price == null) {
            throw new CustomException("商品不存在或已下架");
        }
        shoppingCart.setAmount(price);
        ShoppingCart exist = getOne(itemQuery(shoppingCart), false);
        if (exist != null) {
            exist.setNumber((exist.getNumber() == null ? 0 : exist.getNumber()) + 1);
            exist.setAmount(price);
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
            // 兼容历史无规格记录：同菜品仅一条记录时按菜品宽松匹配，避免减号失效
            exist = fallbackSingle(shoppingCart);
        }
        if (exist == null) {
            ShoppingCart empty = new ShoppingCart();
            empty.setNumber(0);
            return empty;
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

    /** 精确匹配不到时，若该菜品/套餐在购物车中只有一条记录则用它，多规格时不猜，避免误删 */
    private ShoppingCart fallbackSingle(ShoppingCart item) {
        if (item.getDishId() == null && item.getSetmealId() == null) {
            return null;
        }
        LambdaQueryWrapper<ShoppingCart> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ShoppingCart::getUserId, currentUserId())
                .eq(item.getDishId() != null, ShoppingCart::getDishId, item.getDishId())
                .eq(item.getSetmealId() != null, ShoppingCart::getSetmealId, item.getSetmealId());
        List<ShoppingCart> candidates = list(wrapper);
        return candidates.size() == 1 ? candidates.get(0) : null;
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
