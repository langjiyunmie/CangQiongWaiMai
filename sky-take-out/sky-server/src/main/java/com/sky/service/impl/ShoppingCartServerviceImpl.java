package com.sky.service.impl;

import com.sky.context.BaseContext;
import com.sky.dto.ShoppingCartDTO;
import com.sky.entity.Dish;
import com.sky.entity.Setmeal;
import com.sky.entity.ShoppingCart;
import com.sky.mapper.DishMapper;
import com.sky.mapper.SetmealMapper;
import com.sky.mapper.ShoppingCartMapper;
import com.sky.service.ShoppingCartServervice;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Slf4j
public class ShoppingCartServerviceImpl implements ShoppingCartServervice {
    @Autowired
    private ShoppingCartMapper shoppingCartMapper;
    @Autowired
    private DishMapper dishMapper;
    @Autowired
    private SetmealMapper setmealMapper;

    /**
     * 查看购物车
     * @return
     */
    public List<ShoppingCart> list(){
        log.info("查看购物车");
        ShoppingCart shoppingCart = new ShoppingCart();
        Long userId = BaseContext.getCurrentId();
        shoppingCart.setUserId(userId);
        List<ShoppingCart> shoppingCarts = shoppingCartMapper.list(shoppingCart);
        return shoppingCarts;
    }

    /**
     * 购物车菜品添加
     * @param shoppingCartDTO
     */
    public void add(ShoppingCartDTO shoppingCartDTO){
        log.info("购物车菜品添加：{}",shoppingCartDTO);
        ShoppingCart shoppingCart = new ShoppingCart();
        BeanUtils.copyProperties(shoppingCartDTO,shoppingCart);
        shoppingCart.setUserId(BaseContext.getCurrentId());
        // 这里只会返回一个购物车菜品，这里我们只需要一个菜品数据，并针对其进行处理
        // 如果add前购物车已经存在，则数量加一。
        // list方法是通用性的，在查看购物车时，返回的是包含多个菜品的数据，在这里就是一个数据处理
        List<ShoppingCart> shoppingCarts = shoppingCartMapper.list(shoppingCart);
        if(shoppingCarts.size() > 0){
            Integer number = shoppingCarts.get(0).getNumber();
            shoppingCarts.get(0).setNumber(number + 1);
            shoppingCartMapper.update(shoppingCarts.get(0));
        }else{ // 不存在则插入一个数据
            Long dishId = shoppingCartDTO.getDishId();
            Long setmealId = shoppingCartDTO.getSetmealId();
            if(dishId != null){
                Dish dish = dishMapper.getById(dishId);
                shoppingCart.setName(dish.getName());
                shoppingCart.setAmount(dish.getPrice());
                shoppingCart.setImage(dish.getImage());
            }else {
                Setmeal bySetmealId = setmealMapper.getBySetmealId(setmealId);
                shoppingCart.setName(bySetmealId.getName());
                shoppingCart.setAmount(bySetmealId.getPrice());
                shoppingCart.setImage(bySetmealId.getImage());
            }
            shoppingCart.setNumber(1);
            shoppingCart.setCreateTime(LocalDateTime.now());
            shoppingCartMapper.insert(shoppingCart);
        }
    }

    /**
     *
     * @param shoppingCartDTO
     */
    public void sub(ShoppingCartDTO shoppingCartDTO){
        log.info("删减购物车的一个的菜品");
        ShoppingCart shoppingCart = new ShoppingCart();
        BeanUtils.copyProperties(shoppingCartDTO,shoppingCart);
        shoppingCart.setUserId(BaseContext.getCurrentId());

        List<ShoppingCart> list = shoppingCartMapper.list(shoppingCart);
        Integer number = list.get(0).getNumber();
        if(number > 1){
            list.get(0).setNumber(number - 1);
            shoppingCartMapper.update(list.get(0));
        } else {
            shoppingCartMapper.delete(list.get(0));
        }
    }

    public void clean(){
        log.info("清空购物车");
        ShoppingCart shoppingCart = new ShoppingCart();
        shoppingCart.setUserId(BaseContext.getCurrentId());
        shoppingCartMapper.delete(shoppingCart);
    }
}
