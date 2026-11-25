package com.fruitsales.controller;

import com.fruitsales.common.Result;
import com.fruitsales.entity.UserAddress;
import com.fruitsales.service.UserAddressService;
import com.fruitsales.service.impl.SysUserServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/address")
public class UserAddressController {

    @Autowired
    private UserAddressService userAddressService;

    private Integer getUserId(String token) {
        if (token == null || !SysUserServiceImpl.TOKEN_MAP.containsKey(token)) {
            return null;
        }
        return SysUserServiceImpl.TOKEN_MAP.get(token);
    }

    @GetMapping("/list")
    public Result<List<UserAddress>> list(@RequestHeader(value = "token", required = false) String token) {
        Integer userId = getUserId(token);
        if (userId == null) {
            return Result.error(401, "未登录或登录已过期");
        }
        List<UserAddress> list = userAddressService.listByUserId(userId);
        return Result.success(list);
    }

    @GetMapping("/default")
    public Result<UserAddress> getDefault(@RequestHeader(value = "token", required = false) String token) {
        Integer userId = getUserId(token);
        if (userId == null) {
            return Result.error(401, "未登录或登录已过期");
        }
        UserAddress address = userAddressService.getDefaultByUserId(userId);
        return Result.success(address);
    }

    @PostMapping
    public Result<?> save(@RequestBody UserAddress address,
                          @RequestHeader(value = "token", required = false) String token) {
        Integer userId = getUserId(token);
        if (userId == null) {
            return Result.error(401, "未登录或登录已过期");
        }
        address.setUserId(userId);
        try {
            userAddressService.save(address);
            return Result.success();
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping
    public Result<?> update(@RequestBody UserAddress address,
                            @RequestHeader(value = "token", required = false) String token) {
        Integer userId = getUserId(token);
        if (userId == null) {
            return Result.error(401, "未登录或登录已过期");
        }
        address.setUserId(userId);
        try {
            userAddressService.update(address);
            return Result.success();
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Integer id,
                            @RequestHeader(value = "token", required = false) String token) {
        Integer userId = getUserId(token);
        if (userId == null) {
            return Result.error(401, "未登录或登录已过期");
        }
        try {
            userAddressService.delete(userId, id);
            return Result.success();
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/default/{id}")
    public Result<?> setDefault(@PathVariable Integer id,
                                @RequestHeader(value = "token", required = false) String token) {
        Integer userId = getUserId(token);
        if (userId == null) {
            return Result.error(401, "未登录或登录已过期");
        }
        try {
            userAddressService.setDefault(userId, id);
            return Result.success();
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }
}
