package com.mhd.interview.module.system.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mhd.interview.common.util.collection.CollectionUtils;
import com.mhd.interview.common.util.mybatis.LambdaQueryWrapperX;
import com.mhd.interview.common.util.mybatis.MybatisPlusUtils;
import com.mhd.interview.common.constant.GlobalConstant;
import com.mhd.interview.module.system.entity.SystemUserRole;
import com.mhd.interview.module.system.mapper.SystemUserRoleMapper;
import com.mhd.interview.module.system.service.SystemUserRoleService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.util.List;
import java.util.Set;

/**
 * @author zhao-hao-dong
 **/
@Service
public class SystemUserRoleServiceImpl extends ServiceImpl<SystemUserRoleMapper, SystemUserRole>
        implements SystemUserRoleService {
    @Resource
    private SystemUserRoleService systemUserRoleService;

    @Override
    public List<SystemUserRole> meGetListByRoleId(Long roleId) {
        return MybatisPlusUtils.selectListByColumn(this, SystemUserRole::getRoleId, roleId);
    }

    @Override
    public List<SystemUserRole> meGetListByUserId(Long userId) {
        return MybatisPlusUtils.selectListByColumn(this, SystemUserRole::getUserId, userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void meAddByUserId(Long userId, Set<Long> roleIds) {
        List<SystemUserRole> systemUserRolesList = CollectionUtils.convertList(roleIds, roleId -> {
            SystemUserRole userRole = new SystemUserRole();
            userRole
                    .setUserId(userId)
                    .setRoleId(roleId);
            return userRole;
        });
        this.saveBatch(systemUserRolesList, GlobalConstant.ADD_BATCH_SIZE);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void meUpdateByUserId(Long userId, Set<Long> roleIds) {
        // 获得用户拥有角色编号
        List<SystemUserRole> oldSystemUserRoleList = this.meGetListByUserId(userId);
        // 计算需要新增和删除的角色编号
        Set<Long> oldList = CollectionUtils.convertSet(oldSystemUserRoleList, SystemUserRole::getRoleId);
        List<List<Long>> resList = CollectionUtils.diffList(oldList, roleIds, Long::equals);
        List<Long> addList = resList.get(0);
        List<Long> delList = resList.get(2);
        if (CollUtil.isNotEmpty(addList)) {
            this.meAddByUserId(userId, CollectionUtils.convertSet(addList, Long::valueOf));
        }
        if (CollUtil.isNotEmpty(delList)) {
            LambdaQueryWrapperX<SystemUserRole> queryWrapper = new LambdaQueryWrapperX<SystemUserRole>()
                    .eq(SystemUserRole::getUserId, userId)
                    .in(SystemUserRole::getRoleId, delList);
            this.remove(queryWrapper);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void meDelByUserIds(Set<Long> userIds) {
        MybatisPlusUtils.deleteByColumnList(this, SystemUserRole::getUserId, userIds);
    }
}
