package com.mhd.interview.module.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mhd.interview.module.system.entity.SystemMenu;
import com.mhd.interview.module.system.model.menu.SystemMenuBuildVO;
import com.mhd.interview.module.system.model.menu.SystemMenuQueryReqDTO;
import com.mhd.interview.module.system.model.menu.SystemMenuSaveReqDTO;
import com.mhd.interview.module.system.model.menu.SystemMenuVO;

import java.io.Serializable;
import java.util.List;
import java.util.Set;

/**
 * @author zhao-hao-dong
 **/
public interface SystemMenuService extends IService<SystemMenu> {
    /**
     * 查询所有数据
     */
    List<SystemMenu> meGetListAll(SystemMenuQueryReqDTO systemMenuQueryReqDTO);

    /**
     * 根据id查询数据
     */
    List<SystemMenu> meGetListByIds(Set<Long> ids);

    /**
     * 构建有序树形结构
     */
    List<SystemMenuVO> meBuildTree(List<SystemMenu> menus);

    /**
     * 构建菜单树形结构
     */
    List<SystemMenuBuildVO> meBuildMenuTree(List<SystemMenu> menus);

    /**
     * 查询单个数据
     */
    SystemMenu meGetById(Serializable id);

    /**
     * 新增
     */
    void meAdd(SystemMenuSaveReqDTO systemMenuSaveReqDTO);

    /**
     * 修改
     */
    void meUpdate(SystemMenuSaveReqDTO systemMenuSaveReqDTO);

    /**
     * 删除
     */
    void meDel(Set<Long> ids);

    /**
     * 获取所有子菜单，包含自己
     */
    Set<SystemMenu> meGetAllChildMenus(Set<Long> ids);
}
