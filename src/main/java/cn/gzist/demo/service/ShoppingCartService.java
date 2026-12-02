package cn.gzist.demo.service;

import com.baomidou.mybatisplus.extension.service.IService;
import cn.gzist.demo.entity.ShoppingCart;

import java.util.List;

public interface ShoppingCartService extends IService<ShoppingCart> {

    ShoppingCart add(ShoppingCart shoppingCart);

    ShoppingCart sub(ShoppingCart shoppingCart);

    List<ShoppingCart> listCurrent();

    void clean();
}
