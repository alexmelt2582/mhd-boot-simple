package com.mhd.interview.module.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mhd.interview.module.system.entity.SystemUserRole;

import java.util.List;
import java.util.Set;

/**
 * @author zhao-hao-dong
 **/
public interface SystemUserRoleService extends IService<SystemUserRole> {

    /**
     * 根据角色id查询所有数据
     */
    List<SystemUserRole> meGetListByRoleId(Long roleId);

    /**
     * 根据用户id查询所有数据
     */
    List<SystemUserRole> meGetListByUserId(Long userId);

    /**
     * 根据用户id，添加对应的角色
     */
    void meAddByUserId(Long userId, Set<Long> roleIds);

    /**
     * 根据用户id，修改对应的角色
     */
    void meUpdateByUserId(Long userId, Set<Long> roleIds);

    /**
     * 根据用户id删除数据
     */
    void meDelByUserIds(Set<Long> userIds);
}
