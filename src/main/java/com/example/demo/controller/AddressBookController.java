package com.example.demo.controller;

import com.example.demo.common.CustomException;
import com.example.demo.common.R;
import com.example.demo.entity.AddressBook;
import com.example.demo.service.AddressBookService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/addressBook")
public class AddressBookController {

    private final AddressBookService addressBookService;

    public AddressBookController(AddressBookService addressBookService) {
        this.addressBookService = addressBookService;
    }

    @PostMapping
    public R<AddressBook> save(@RequestBody AddressBook addressBook) {
        addressBookService.saveAddress(addressBook);
        return R.ok(addressBook);
    }

    @PutMapping("/default")
    public R<AddressBook> setDefault(@RequestBody AddressBook addressBook) {
        return R.ok(addressBookService.setDefault(addressBook.getId()));
    }

    @GetMapping("/default")
    public R<AddressBook> getDefault() {
        return R.ok(addressBookService.getDefault());
    }

    @GetMapping("/lastUpdate")
    public R<AddressBook> lastUpdate() {
        return R.ok(addressBookService.getLastUpdate());
    }

    @GetMapping("/list")
    public R<List<AddressBook>> list() {
        return R.ok(addressBookService.listCurrent());
    }

    @GetMapping("/{id}")
    public R<AddressBook> getById(@PathVariable Long id) {
        AddressBook addressBook = addressBookService.getById(id);
        if (addressBook == null) {
            throw new CustomException("没有找到该对象");
        }
        return R.ok(addressBook);
    }

    @PutMapping
    public R<String> update(@RequestBody AddressBook addressBook) {
        if (addressBook.getId() == null) {
            throw new CustomException("id不能为空");
        }
        addressBookService.updateAddress(addressBook);
        return R.ok("修改成功");
    }

    @DeleteMapping
    public R<String> delete(@RequestParam("ids") Long id) {
        addressBookService.removeAddress(id);
        return R.ok("删除成功");
    }
}
