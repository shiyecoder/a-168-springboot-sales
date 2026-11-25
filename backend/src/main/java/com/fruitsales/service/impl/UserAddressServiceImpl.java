package com.fruitsales.service.impl;

import com.fruitsales.entity.UserAddress;
import com.fruitsales.mapper.UserAddressMapper;
import com.fruitsales.service.UserAddressService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserAddressServiceImpl implements UserAddressService {

    @Autowired
    private UserAddressMapper userAddressMapper;

    @Override
    public List<UserAddress> listByUserId(Integer userId) {
        return userAddressMapper.selectByUserId(userId);
    }

    @Override
    public UserAddress getById(Integer id) {
        return userAddressMapper.selectById(id);
    }

    @Override
    public UserAddress getDefaultByUserId(Integer userId) {
        return userAddressMapper.selectDefaultByUserId(userId);
    }

    @Override
    @Transactional
    public void save(UserAddress address) {
        if (address.getIsDefault() != null && address.getIsDefault() == 1) {
            userAddressMapper.clearDefault(address.getUserId());
        }
        userAddressMapper.insert(address);
    }

    @Override
    @Transactional
    public void update(UserAddress address) {
        if (address.getIsDefault() != null && address.getIsDefault() == 1) {
            userAddressMapper.clearDefault(address.getUserId());
        }
        userAddressMapper.update(address);
    }

    @Override
    public void delete(Integer userId, Integer id) {
        UserAddress address = userAddressMapper.selectById(id);
        if (address == null) {
            throw new RuntimeException("地址不存在");
        }
        if (!address.getUserId().equals(userId)) {
            throw new RuntimeException("无权删除该地址");
        }
        userAddressMapper.delete(id);
    }

    @Override
    @Transactional
    public void setDefault(Integer userId, Integer addressId) {
        UserAddress address = userAddressMapper.selectById(addressId);
        if (address == null) {
            throw new RuntimeException("地址不存在");
        }
        if (!address.getUserId().equals(userId)) {
            throw new RuntimeException("无权操作该地址");
        }
        userAddressMapper.clearDefault(userId);
        userAddressMapper.setDefault(addressId);
    }
}
