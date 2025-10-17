package com.sky.mapper;

import com.sky.entity.Dish;
import com.sky.entity.ShoppingCart;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface ShoppingCartMapper {

    // @Select("SELECT * from shopping_cart")：这样会查询所有用户的数据，可是我们只需要当前点餐用户的数据
    List<ShoppingCart> list(ShoppingCart shoppingCart);

    /**
     * 更新购物车中菜品的数据
     * @param shoppingCart
     */
    void update(ShoppingCart shoppingCart);

    /**
     * 购物车中插入数据
     * @param shoppingCart
     */
    void insert(ShoppingCart shoppingCart);

    void delete(ShoppingCart shoppingCart);

    /**
     * 批量插入购物测数据
     * @param shoppingCarts
     */
    void insertBatch(List<ShoppingCart> shoppingCarts);
}
