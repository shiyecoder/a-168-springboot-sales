package com.fruitsales.service;

import com.fruitsales.common.PageResult;
import com.fruitsales.entity.SysRole;

import java.util.List;

/**
 * 系统角色服务接口
 * 定义角色相关的业务逻辑方法
 */
public interface SysRoleService {

    /**
     * 分页查询角色列表
     *
     * @param pageNum  当前页码
     * @param pageSize 每页大小
     * @param keyword  搜索关键词
     * @param status   角色状态
     * @return 分页结果
     */
    PageResult<SysRole> list(int pageNum, int pageSize, String keyword, Integer status);

    /**
     * 查询所有角色（不分页，用于下拉选择）
     *
     * @return 角色列表
     */
    List<SysRole> listAll();

    /**
     * 根据ID查询角色
     *
     * @param id 角色ID
     * @return 角色信息
     */
    SysRole getById(Integer id);

    /**
     * 新增角色
     *
     * @param role 角色信息
     */
    void save(SysRole role);

    /**
     * 更新角色
     *
     * @param role 角色信息
     */
    void update(SysRole role);

    /**
     * 删除角色
     *
     * @param id 角色ID
     */
    void delete(Integer id);
}
