package com.mhd.interview.module.system.controller;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import com.mhd.interview.common.responsedata.BaseResponse;
import com.mhd.interview.common.responsedata.BaseResultUtils;
import com.mhd.interview.common.util.collection.CollectionUtils;
import com.mhd.interview.common.util.validation.group.AddGroup;
import com.mhd.interview.common.util.validation.group.UpdateGroup;
import com.mhd.interview.operatelog.core.annotation.OperateLog;
import com.mhd.interview.operatelog.core.enums.OperateTypeEnum;
import com.mhd.interview.holder.LoginUserContextHolder;
import com.mhd.interview.module.system.entity.SystemMenu;
import com.mhd.interview.module.system.entity.SystemRoleMenu;
import com.mhd.interview.module.system.entity.SystemUserRole;
import com.mhd.interview.module.system.model.menu.SystemMenuBuildVO;
import com.mhd.interview.module.system.model.menu.SystemMenuQueryReqDTO;
import com.mhd.interview.module.system.model.menu.SystemMenuSaveReqDTO;
import com.mhd.interview.module.system.model.menu.SystemMenuVO;
import com.mhd.interview.module.system.service.SystemMenuService;
import com.mhd.interview.module.system.service.SystemRoleMenuService;
import com.mhd.interview.module.system.service.SystemUserRoleService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

/**
 * @author zhao-hao-dong
 **/
@RestController
@RequestMapping("/api/system/menu")
@Validated
public class SystemMenuController {
    @Resource
    private SystemRoleMenuService systemRoleMenuService;
    @Resource
    private SystemUserRoleService systemUserRoleService;
    @Resource
    private SystemMenuService systemMenuService;

    @GetMapping("/build")
    public BaseResponse<List<SystemMenuBuildVO>> build() {
        // 获得角色列表
        List<SystemUserRole> currentUserRoleList = systemUserRoleService.meGetListByUserId(LoginUserContextHolder.getCurrentUserId());
        Set<Long> roleIds = CollectionUtils.convertSet(currentUserRoleList, SystemUserRole::getRoleId);
        if (CollUtil.isEmpty(roleIds)) {
            return BaseResultUtils.successOfData(Collections.emptyList());
        }
        // 获得菜单列表
        List<SystemRoleMenu> systemRoleMenuList = systemRoleMenuService.meGetListByRoleIds(roleIds);
        Set<Long> menuIds = CollectionUtils.convertSet(systemRoleMenuList, SystemRoleMenu::getMenuId);
        if (CollUtil.isEmpty(menuIds)) {
            return BaseResultUtils.successOfData(Collections.emptyList());
        }
        List<SystemMenu> menuList = systemMenuService.meGetListByIds(menuIds);
        List<SystemMenuBuildVO> systemMenuBuildVOS = systemMenuService.meBuildMenuTree(menuList);
        return BaseResultUtils.successOfData(systemMenuBuildVOS);
    }

    /**
     * 查询所有列表
     */
    @GetMapping("/listAll")
    public BaseResponse<List<SystemMenuVO>> listAll(@Valid SystemMenuQueryReqDTO systemMenuQueryReqDTO) {
        List<SystemMenu> systemMenus = systemMenuService.meGetListAll(systemMenuQueryReqDTO);
        systemMenus.sort(Comparator.comparing(SystemMenu::getSort));
        List<SystemMenuVO> systemMenuVOList = BeanUtil.copyToList(systemMenus, SystemMenuVO.class);
        return BaseResultUtils.successOfData(systemMenuVOList);
    }

    /**
     * 根据角色ID查询所有列表
     */
    @GetMapping("/listByRole")
    public BaseResponse<List<SystemMenuVO>> listByRole(@NotNull(message = "角色ID不能为空") Long roleId) {
        // 获得菜单列表
        List<SystemRoleMenu> systemRoleMenuList = systemRoleMenuService.meGetListByRoleIds(CollUtil.newHashSet(roleId));
        Set<Long> menuIds = CollectionUtils.convertSet(systemRoleMenuList, SystemRoleMenu::getMenuId);
        if (CollUtil.isEmpty(menuIds)) {
            return BaseResultUtils.successOfData(Collections.emptyList());
        }
        List<SystemMenu> menuList = systemMenuService.meGetListByIds(menuIds);
        List<SystemMenuVO> systemMenuVOList = BeanUtil.copyToList(menuList, SystemMenuVO.class);
        return BaseResultUtils.successOfData(systemMenuVOList);
    }

    /**
     * 根据父ID查询所有列表
     */
    @GetMapping("/listChild")
    public BaseResponse<List<SystemMenuVO>> listChild(@NotNull(message = "菜单ID不能为空") Long parentId) {
        // 获得菜单列表
        Set<SystemMenu> systemMenuSet = systemMenuService.meGetAllChildMenus(CollUtil.newHashSet(parentId));
        List<SystemMenuVO> systemMenuVOList = BeanUtil.copyToList(systemMenuSet, SystemMenuVO.class);
        return BaseResultUtils.successOfData(systemMenuVOList);
    }

    /**
     * 查询单个数据
     */
    @GetMapping("/get")
    public BaseResponse<SystemMenuVO> get(@NotNull(message = "ID不能为空") Long id) {
        SystemMenu systemMenu = systemMenuService.meGetById(id);
        return BaseResultUtils.successOfData(BeanUtil.toBean(systemMenu, SystemMenuVO.class));
    }

    /**
     * 新增
     */
    @PostMapping("/create")
    @OperateLog(module = "菜单管理", description = "新增菜单", type = OperateTypeEnum.CREATE)
    public BaseResponse<Object> create(@Validated(AddGroup.class) @RequestBody SystemMenuSaveReqDTO systemMenuSaveReqDTO) {
        systemMenuService.meAdd(systemMenuSaveReqDTO);
        return BaseResultUtils.success();
    }

    /**
     * 修改
     */
    @PutMapping("/update")
    @OperateLog(module = "菜单管理", description = "修改菜单", type = OperateTypeEnum.UPDATE)
    public BaseResponse<Object> update(@Validated(UpdateGroup.class) @RequestBody SystemMenuSaveReqDTO systemMenuSaveReqDTO) {
        systemMenuService.meUpdate(systemMenuSaveReqDTO);
        return BaseResultUtils.success();
    }

    /**
     * 删除
     */
    @DeleteMapping("/delete")
    @OperateLog(module = "菜单管理", description = "删除菜单", type = OperateTypeEnum.DELETE)
    public BaseResponse<Object> delete(@NotEmpty(message = "ID不能为空") @RequestBody Set<Long> ids) {
        Set<SystemMenu> systemMenuSet = systemMenuService.meGetAllChildMenus(ids);
        Set<Long> allIds = CollectionUtils.convertSet(systemMenuSet, SystemMenu::getId);
        systemMenuService.meDel(allIds);
        return BaseResultUtils.success();
    }
}
