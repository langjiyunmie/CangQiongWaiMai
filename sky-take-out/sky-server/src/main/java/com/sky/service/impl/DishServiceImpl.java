package com.sky.service.impl;


import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.sky.constant.MessageConstant;
import com.sky.constant.StatusConstant;
import com.sky.context.BaseContext;
import com.sky.dto.DishDTO;
import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.Dish;
import com.sky.entity.DishFlavor;
import com.sky.entity.Setmeal;
import com.sky.exception.DeletionNotAllowedException;
import com.sky.exception.SetmealEnableFailedException;
import com.sky.mapper.DishFlavorMapper;
import com.sky.mapper.DishMapper;
import com.sky.mapper.SetMealDishMapper;
import com.sky.result.PageResult;
import com.sky.service.DishService;
import com.sky.vo.DishVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.yaml.snakeyaml.events.Event;

import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
public class DishServiceImpl implements DishService {
    @Autowired
    private DishMapper dishMapper;
    @Autowired
    private DishFlavorMapper dishFlavorMapper;
    @Autowired
    private SetMealDishMapper setMealDishMapper;

    /**
     * 新增菜品和对应的口味
     * @param dishDTO
     * @Transactional: 保证方法的原子性，要么全成功要么全失败
     */
    @Transactional
    public void saveWithFlavor(DishDTO dishDTO){
        Dish dish = new Dish();
        BeanUtils.copyProperties(dishDTO,dish);
        // 向菜品表插入一条数据
        dishMapper.insert(dish);

        // 获取insert语句生成的主键值
        Long dishId = dish.getId();


        List<DishFlavor> flavors = dishDTO.getFlavors();
        if(flavors != null && !flavors.isEmpty()){
            flavors.forEach(dishFlavor -> {
                dishFlavor.setDishId(dishId);
            });
            // 向口味表插入n条数据
            dishFlavorMapper.insertBatch(flavors);
        }

    }

    /**
     * 菜品分页查询
     * @param dishPageQueryDTO
     */
    public PageResult pageQuery(DishPageQueryDTO dishPageQueryDTO){
        PageResult pageResult = new PageResult();
        // 开始分页
        PageHelper.startPage(dishPageQueryDTO.getPage(),dishPageQueryDTO.getPageSize());
        Page<Dish> dishPage = dishMapper.pageQuery(dishPageQueryDTO);

        pageResult.setTotal(dishPage.getTotal());
        pageResult.setRecords(dishPage.getResult());
        return pageResult;

    }

    @Transactional
    public void deleteBatch(List<Long> ids){
        // 如果菜品是在起售阶段，则要进行判断是否可以删除
        for(Long id: ids){
            Dish dish = dishMapper.getById(id);
            if(dish.getStatus() == StatusConstant.ENABLE){
                // 当前菜品处于起售中，不能删除！
                throw new DeletionNotAllowedException(MessageConstant.DISH_ON_SALE);
            }
        }
        // 如果菜品被包含在套餐内，则要进行判断是否删除
        List<Long> setMealDishIds = setMealDishMapper.getSetmealIdsByDishIds(ids);
        if(setMealDishIds != null && !setMealDishIds.isEmpty()){
            // 当前套餐被关联了,不能删除
            throw new DeletionNotAllowedException(MessageConstant.CATEGORY_BE_RELATED_BY_SETMEAL);
        }
        // 删除菜品表中对应的数据
        /*
        *   for(Long id: ids){
            dishMapper.deleteById(id);
            // 删除菜品的对应的口味表中的数据
            dishFlavorMapper.deleteByDishId(id);
        }
        * */

       // 根据菜品id集合批量删除菜品数据
       // sql: delete from dish where id in (1,2,3)
       dishMapper.deleteByIds(ids);

       // 根据菜品id集合批量删除关联的口味数据
        // sql: delete from dis_flavor where dish_id in (1,2,3)
       dishFlavorMapper.deleteByDishIds(ids);

    }

    /**
     * 修改菜品
     * @param dishDTO
     */
    public void updateDishWithFlavor(DishDTO dishDTO){
        // 修改菜品表的基本信息
        Dish dish = new Dish();
        BeanUtils.copyProperties(dishDTO,dish);
        dishMapper.updateDish(dish);
        // 删除原有的口味数据，之后再插入口味数据
        dishFlavorMapper.deleteByDishId(dishDTO.getId());
        List<DishFlavor> flavors = dishDTO.getFlavors();
        if(flavors != null && !flavors.isEmpty()){
            flavors.forEach(dishFlavor -> {
                dishFlavor.setDishId(dish.getId());
            });
            // 向口味表插入n条数据
            dishFlavorMapper.insertBatch(flavors);
        }
    }

    public DishVO getByDishId(Long id){
        DishVO dishVO = new DishVO();
        Dish dish = dishMapper.getById(id);
        BeanUtils.copyProperties(dish,dishVO);
        List<DishFlavor> dishFlavor = dishFlavorMapper.getById(id);
        dishVO.setFlavors(dishFlavor);
        return dishVO;
    }

    public List<Dish> getByCategoryId(Long categoryId){
        List<Dish> dishes = dishMapper.getByCategoryId(categoryId);
        return dishes;
    }

    /**
     * 起售停售菜品
     * @param status
     * @param id
     */
    public void startOrStop(Integer status,Long id){
        Dish dish = Dish.builder().id(id).status(status).build();
        dishMapper.updateDish(dish);
    }

    public List<DishVO> listWithFlavor(Dish dish){
        List<Dish> dishes = dishMapper.getByCategoryIdWithStatus(dish.getCategoryId(),dish.getStatus());
        List<DishVO> dishVOS = new ArrayList<>();
        for(int i = 0; i < dishes.size(); i++){
            // 构建DishVO
            DishVO dishVO = new DishVO();
            BeanUtils.copyProperties(dishes.get(i),dishVO);
            // 根据菜品id获取菜品口味
            List<DishFlavor>  flavorsById = dishMapper.getFlavorById(dishes.get(i).getId());
            dishVO.setFlavors(flavorsById);
            dishVOS.add(dishVO);
        }
        return dishVOS;
    }
}
