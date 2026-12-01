package com.example.demo.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.demo.common.BaseContext;
import com.example.demo.common.CustomException;
import com.example.demo.dao.AddressBookDao;
import com.example.demo.entity.AddressBook;
import com.example.demo.service.AddressBookService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AddressBookServiceImpl extends ServiceImpl<AddressBookDao, AddressBook> implements AddressBookService {

    private Long currentUserId() {
        Long id = BaseContext.getCurrentId();
        if (id == null) {
            throw new CustomException("NOTLOGIN");
        }
        return id;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveAddress(AddressBook addressBook) {
        addressBook.setId(IdWorker.getId());
        addressBook.setUserId(currentUserId());
        if (addressBook.getIsDefault() == null) {
            addressBook.setIsDefault(0);
        }
        if (Integer.valueOf(1).equals(addressBook.getIsDefault())) {
            clearDefault();
        }
        save(addressBook);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AddressBook setDefault(Long id) {
        AddressBook addressBook = getById(id);
        if (addressBook == null || !currentUserId().equals(addressBook.getUserId())) {
            throw new CustomException("没有找到该对象");
        }
        clearDefault();
        AddressBook update = new AddressBook();
        update.setId(id);
        update.setIsDefault(1);
        updateById(update);
        addressBook.setIsDefault(1);
        return addressBook;
    }

    private void clearDefault() {
        AddressBook update = new AddressBook();
        update.setIsDefault(0);
        LambdaQueryWrapper<AddressBook> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AddressBook::getUserId, currentUserId()).eq(AddressBook::getIsDefault, 1);
        update(update, wrapper);
    }

    @Override
    public List<AddressBook> listCurrent() {
        LambdaQueryWrapper<AddressBook> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AddressBook::getUserId, currentUserId())
                .orderByDesc(AddressBook::getUpdateTime);
        return list(wrapper);
    }

    @Override
    public AddressBook getDefault() {
        LambdaQueryWrapper<AddressBook> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AddressBook::getUserId, currentUserId()).eq(AddressBook::getIsDefault, 1);
        AddressBook addressBook = getOne(wrapper, false);
        if (addressBook == null) {
            throw new CustomException("没有找到该对象");
        }
        return addressBook;
    }

    @Override
    public AddressBook getLastUpdate() {
        LambdaQueryWrapper<AddressBook> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AddressBook::getUserId, currentUserId())
                .orderByDesc(AddressBook::getUpdateTime);
        List<AddressBook> list = list(wrapper);
        if (list.isEmpty()) {
            throw new CustomException("没有找到该对象");
        }
        return list.get(0);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateAddress(AddressBook addressBook) {
        AddressBook exist = getById(addressBook.getId());
        if (exist == null || !currentUserId().equals(exist.getUserId())) {
            throw new CustomException("没有找到该对象");
        }
        addressBook.setUserId(currentUserId());
        updateById(addressBook);
        if (Integer.valueOf(1).equals(addressBook.getIsDefault())) {
            LambdaQueryWrapper<AddressBook> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(AddressBook::getUserId, currentUserId())
                    .eq(AddressBook::getIsDefault, 1)
                    .ne(AddressBook::getId, addressBook.getId());
            AddressBook update = new AddressBook();
            update.setIsDefault(0);
            update(update, wrapper);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeAddress(Long id) {
        AddressBook exist = getOwnById(id);
        removeById(exist.getId());
    }

    @Override
    public AddressBook getOwnById(Long id) {
        if (id == null) {
            throw new CustomException("没有找到该对象");
        }
        AddressBook exist = getById(id);
        if (exist == null || !currentUserId().equals(exist.getUserId())) {
            throw new CustomException("没有找到该对象");
        }
        return exist;
    }
}
