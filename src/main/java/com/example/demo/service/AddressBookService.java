package com.example.demo.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.demo.entity.AddressBook;

import java.util.List;

public interface AddressBookService extends IService<AddressBook> {

    void saveAddress(AddressBook addressBook);

    AddressBook setDefault(Long id);

    List<AddressBook> listCurrent();

    AddressBook getDefault();

    AddressBook getLastUpdate();

    void updateAddress(AddressBook addressBook);

    void removeAddress(Long id);

    /** 按 ID 查询地址，仅允许访问当前登录用户自己的地址 */
    AddressBook getOwnById(Long id);
}
