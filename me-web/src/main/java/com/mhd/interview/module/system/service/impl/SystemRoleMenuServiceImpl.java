package com.mhd.interview.module.system.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mhd.interview.common.constant.GlobalConstant;
import com.mhd.interview.common.util.collection.CollectionUtils;
import com.mhd.interview.common.util.mybatis.LambdaQueryWrapperX;
import com.mhd.interview.common.util.mybatis.MybatisPlusUtils;
import jakarta.annotation.Resource;
import com.mhd.interview.module.system.entity.SystemRoleMenu;
import com.mhd.interview.module.system.mapper.SystemRoleMenuMapper;
import com.mhd.interview.module.system.service.SystemRoleMenuService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Set;

/**
 * @author zhao-hao-dong
 **/
@Service
public class SystemRoleMenuServiceImpl extends ServiceImpl<SystemRoleMenuMapper, SystemRoleMenu>
        implements SystemRoleMenuService {
    @Resource
    private SystemRoleMenuService systemRoleMenuService;

    @Override
    public List<SystemRoleMenu> meGetListByRoleIds(Set<Long> roleIds) {
        if (CollUtil.isEmpty(roleIds)) {
            return Collections.emptyList();
        }
        return MybatisPlusUtils.selectListByColumnList(this, SystemRoleMenu::getRoleId, roleIds);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void meAddByRoleId(Long roleId, Set<Long> menuIds) {
        List<SystemRoleMenu> systemRoleMenuList = CollectionUtils.convertList(menuIds, menuId -> {
            SystemRoleMenu roleMenu = new SystemRoleMenu();
            roleMenu
                    .setMenuId(menuId)
                    .setRoleId(roleId);
            return roleMenu;
        });
        this.saveBatch(systemRoleMenuList, GlobalConstant.ADD_BATCH_SIZE);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void meUpdateByRoleId(Long roleId, Set<Long> menuIds) {
        // 获得角色拥有菜单编号
        List<SystemRoleMenu> oldSystemRoleMenuList = MybatisPlusUtils.selectListByColumn(this, SystemRoleMenu::getRoleId, roleId);
        // 计算需要新增和删除的菜单编号
        Set<Long> oldList = CollectionUtils.convertSet(oldSystemRoleMenuList, SystemRoleMenu::getMenuId);
        List<List<Long>> resList = CollectionUtils.diffList(oldList, menuIds, Long::equals);
        List<Long> addList = resList.get(0);
        List<Long> delList = resList.get(2);
        if (CollUtil.isNotEmpty(addList)) {
            systemRoleMenuService.meAddByRoleId(roleId, CollectionUtils.convertSet(addList, Long::valueOf));
        }
        if (CollUtil.isNotEmpty(delList)) {
            LambdaQueryWrapperX<SystemRoleMenu> queryWrapper = new LambdaQueryWrapperX<SystemRoleMenu>()
                    .eq(SystemRoleMenu::getRoleId, roleId)
                    .in(SystemRoleMenu::getMenuId, delList);
            this.remove(queryWrapper);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void meDelByRoleIds(Set<Long> roleIds) {
        MybatisPlusUtils.deleteByColumnList(this, SystemRoleMenu::getRoleId, roleIds);
    }

    @Override
    public void meDelByMenuIds(Set<Long> menuIds) {
        MybatisPlusUtils.deleteByColumnList(this, SystemRoleMenu::getMenuId, menuIds);
    }
}
