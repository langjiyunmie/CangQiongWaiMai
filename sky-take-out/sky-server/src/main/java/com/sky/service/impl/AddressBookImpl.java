package com.sky.service.impl;

import com.sky.context.BaseContext;
import com.sky.entity.AddressBook;
import com.sky.mapper.AddressBookMapper;
import com.sky.service.AddressBookService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Slf4j
public class AddressBookImpl implements AddressBookService {

    @Autowired
    private AddressBookMapper addressBookMapper;

    /**
     * 新增地址
     * @param addressBook
     */
    public void add(AddressBook addressBook) {
        log.info("新增地址:{}",addressBook);
        addressBook.setUserId(BaseContext.getCurrentId());
        List<AddressBook> addressCount = addressBookMapper.list(addressBook);
        if(addressCount.size() == 1){
            addressBook.setIsDefault(1);
        }else {
            addressBook.setIsDefault(0);
        }
        addressBookMapper.add(addressBook);
    }

    /**
     * 查询当前用户的所有地址
     * @param addressBook
     * @return
     */
    public List<AddressBook> list(AddressBook addressBook){
        log.info("查询当前用户的所有地址：{}",addressBook);
        return addressBookMapper.list(addressBook);
    }

    /**
     * 根据id查询地址
     * @param id
     * @return
     */
    public AddressBook getById(Long id){
        log.info("根据id查询地址:{}",id);
        AddressBook addressBook = addressBookMapper.getById(id);
        return addressBook;
    }

    /**
     * 根据id修改地址
     * @param addressBook
     */
    public void update(AddressBook addressBook){
        log.info("根据id修改地址：{}",addressBook);
        addressBookMapper.update(addressBook);
    }

    /**
     * 设置默认地址
     * 如果第一步成功，第二步失败，那么第一步的操作应该回滚，否则用户将没有默认地址，而且之前取消默认的操作也不符合预期。
     * 如果第一步失败，第二步自然也不会执行。
     * @param addressBook
     */
    @Transactional
    public void setDefault(AddressBook addressBook){
        log.info("设置默认地址：{}",addressBook);
        //1、将当前用户的所有地址修改为非默认地址 update address_book set is_default = ? where user_id = ?
        addressBook.setIsDefault(0);
        addressBook.setUserId(BaseContext.getCurrentId());
        addressBookMapper.updateIsDefaultByUserId(addressBook);

        //2、将当前地址改为默认地址 update address_book set is_default = ? where id = ?
        addressBook.setIsDefault(1);
        addressBookMapper.update(addressBook);
    }

    /**
     * 根据id删除地址
     * @param id
     */
    public void deleteById(Long id ){
        log.info("根据id删除地址：{}",id);
        addressBookMapper.deleteById(id);
    }

}
