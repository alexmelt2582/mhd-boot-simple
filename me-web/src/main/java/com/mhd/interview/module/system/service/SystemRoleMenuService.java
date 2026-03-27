package com.mhd.interview.module.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mhd.interview.module.system.entity.SystemRoleMenu;

import java.util.List;
import java.util.Set;

/**
 * @author zhao-hao-dong
 **/
public interface SystemRoleMenuService extends IService<SystemRoleMenu> {
    /**
     * 根据角色id查询所有数据
     */
    List<SystemRoleMenu> meGetListByRoleIds(Set<Long> roleIds);

    /**
     * 根据角色id，添加对应的菜单
     */
    void meAddByRoleId(Long roleId, Set<Long> menuIds);

    /**
     * 根据用户id，修改对应的角色
     */
    void meUpdateByRoleId(Long roleId, Set<Long> menuIds);

    /**
     * 根据用户id删除数据
     */
    void meDelByRoleIds(Set<Long> roleIds);

    /**
     * 根据菜单id删除数据
     */
    void meDelByMenuIds(Set<Long> menuIds);
}
