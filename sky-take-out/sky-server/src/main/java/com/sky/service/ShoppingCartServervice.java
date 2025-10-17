package com.sky.service;


import com.sky.dto.OrdersPageQueryDTO;
import com.sky.dto.ShoppingCartDTO;
import com.sky.entity.ShoppingCart;
import com.sky.result.PageResult;

import java.util.List;

public interface ShoppingCartServervice {
    /***
     * 查看购物车
     * @return
     */
    List<ShoppingCart> list();

    /**
     * 购物车菜品添加
     * @param shoppingCartDTO
     */
    void add(ShoppingCartDTO shoppingCartDTO);

    /**
     * 删除购物车中的一个菜品
     * @param shoppingCartDTO
     */
    void sub(ShoppingCartDTO shoppingCartDTO);

    /**
     * 清空购物车
     */
    void clean();


}
