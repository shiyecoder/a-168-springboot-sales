package com.fruitsales.mapper;

import com.fruitsales.entity.UserAddress;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface UserAddressMapper {

    List<UserAddress> selectByUserId(@Param("userId") Integer userId);

    UserAddress selectById(@Param("id") Integer id);

    UserAddress selectDefaultByUserId(@Param("userId") Integer userId);

    int insert(UserAddress address);

    int update(UserAddress address);

    int delete(@Param("id") Integer id);

    int clearDefault(@Param("userId") Integer userId);

    int setDefault(@Param("id") Integer id);
}
