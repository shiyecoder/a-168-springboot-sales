package com.fruitsales.service;

import com.fruitsales.entity.UserAddress;

import java.util.List;

public interface UserAddressService {

    List<UserAddress> listByUserId(Integer userId);

    UserAddress getById(Integer id);

    UserAddress getDefaultByUserId(Integer userId);

    void save(UserAddress address);

    void update(UserAddress address);

    void delete(Integer userId, Integer id);

    void setDefault(Integer userId, Integer addressId);
}
