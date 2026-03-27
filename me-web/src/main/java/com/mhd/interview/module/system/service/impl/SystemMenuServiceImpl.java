package com.mhd.interview.module.system.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import com.mhd.interview.common.enums.ErrorCodeEnum;
import com.mhd.interview.common.exception.BusinessException;
import com.mhd.interview.common.util.collection.CollectionUtils;
import com.mhd.interview.common.util.date.DateUtils;
import com.mhd.interview.common.util.mybatis.LambdaQueryWrapperX;
import com.mhd.interview.common.util.mybatis.LambdaUpdateWrapperX;
import com.mhd.interview.common.util.mybatis.MybatisPlusUtils;
import com.mhd.interview.common.constant.GlobalConstant;
import com.mhd.interview.common.enums.CommonStatusEnum;
import com.mhd.interview.common.enums.MenuTypeEnum;
import com.mhd.interview.holder.LoginUserContextHolder;
import com.mhd.interview.module.system.entity.SystemMenu;
import com.mhd.interview.module.system.mapper.SystemMenuMapper;
import com.mhd.interview.module.system.model.menu.SystemMenuBuildVO;
import com.mhd.interview.module.system.model.menu.SystemMenuQueryReqDTO;
import com.mhd.interview.module.system.model.menu.SystemMenuSaveReqDTO;
import com.mhd.interview.module.system.model.menu.SystemMenuVO;
import com.mhd.interview.module.system.service.SystemMenuService;
import com.mhd.interview.module.system.service.SystemRoleMenuService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.*;

/**
 * @author zhao-hao-dong
 **/
@Service
@Slf4j
public class SystemMenuServiceImpl extends ServiceImpl<SystemMenuMapper, SystemMenu>
        implements SystemMenuService {
    @Resource
    private SystemRoleMenuService systemRoleMenuService;

    @Override
    public List<SystemMenu> meGetListAll(SystemMenuQueryReqDTO systemMenuQueryReqDTO) {
        if (systemMenuQueryReqDTO == null) {
            return this.list();
        }
        LambdaQueryWrapperX<SystemMenu> queryWrapperX = new LambdaQueryWrapperX<>();
        queryWrapperX
                .likeIfPresent(SystemMenu::getTitle, systemMenuQueryReqDTO.getTitle());
        return this.list(queryWrapperX);
    }

    @Override
    public List<SystemMenu> meGetListByIds(Set<Long> ids) {
        if (CollUtil.isEmpty(ids)) {
            return Collections.emptyList();
        }
        return MybatisPlusUtils.selectListByColumnList(this, SystemMenu::getId, ids);
    }

    @Override
    public List<SystemMenuVO> meBuildTree(List<SystemMenu> menus) {
        if (CollUtil.isEmpty(menus)) {
            return Collections.emptyList();
        }
        // 排序，保证菜单的有序性
        menus.sort(Comparator.comparing(SystemMenu::getSort));
        // 构建菜单树
        Map<Long, SystemMenuVO> treeNodeMap = new LinkedHashMap<>();
        menus.forEach(menu -> {
            SystemMenuVO systemMenuVO = BeanUtil.toBean(menu, SystemMenuVO.class);
            treeNodeMap.put(menu.getId(), systemMenuVO);
        });
        // 处理父子关系
        treeNodeMap.values().stream().filter(node -> node.getParentId() != null && !GlobalConstant.MENU_ROOT.equals(node.getParentId())).forEach(childNode -> {
            // 获得父节点
            SystemMenuVO parentNode = treeNodeMap.get(childNode.getParentId());
            if (parentNode == null) {
                log.error("[buildTree][resource({}) 找不到父资源({})]", childNode.getId(), childNode.getParentId());
                return;
            }
            // 将自己添加到父节点中
            if (parentNode.getChildren() == null) {
                parentNode.setChildren(new ArrayList<>());
            }
            parentNode.getChildren().add(childNode);
        });
        // 获得到所有的根节点
        return CollectionUtils.filterList(treeNodeMap.values(), node -> node.getParentId() == null || GlobalConstant.MENU_ROOT.equals(node.getParentId()));

    }

    public List<SystemMenuBuildVO> meBuildMenuTree(List<SystemMenu> menus) {
        if (CollUtil.isEmpty(menus)) {
            return Collections.emptyList();
        }
        // 移除按钮
        menus.removeIf(menu -> menu.getType().equals(MenuTypeEnum.BUTTON.getCode()));
        // 排序，保证菜单的有序性
        menus.sort(Comparator.comparing(SystemMenu::getSort));
        Set<Long> menuParentIds = CollectionUtils.convertSet(menus, SystemMenu::getParentId);
        // 构建菜单树
        Map<Long, SystemMenuBuildVO> treeNodeMap = new LinkedHashMap<>();
        menus.forEach(menu -> {
            SystemMenuBuildVO systemMenuBuildVO = BeanUtil.toBeanIgnoreError(menu, SystemMenuBuildVO.class);
            if (systemMenuBuildVO.getType().equals(MenuTypeEnum.DIR.getCode())) {
                if (systemMenuBuildVO.getParentId() == null || GlobalConstant.MENU_ROOT.equals(systemMenuBuildVO.getParentId())) {
                    systemMenuBuildVO.setComponent("Layout");
                } else {
                    systemMenuBuildVO.setComponent("ParentView");
                }
                if (menuParentIds.contains(systemMenuBuildVO.getId())) {
                    // 当前菜单存在子项
                    systemMenuBuildVO.setRedirect("noRedirect");
                }
            }
            systemMenuBuildVO.setHidden(menu.getHidden() != null ? CommonStatusEnum.ENABLE.getStatus().equals(menu.getHidden()) : null);
            systemMenuBuildVO.setAlwaysShow(menu.getAlwaysShow() != null ? CommonStatusEnum.ENABLE.getStatus().equals(menu.getAlwaysShow()) : null);
            systemMenuBuildVO.setIsIframe(menu.getIsIframe() != null ? CommonStatusEnum.ENABLE.getStatus().equals(menu.getIsIframe()) : null);
            systemMenuBuildVO.setIsBreadcrumb(menu.getIsBreadcrumb() != null ? CommonStatusEnum.ENABLE.getStatus().equals(menu.getIsBreadcrumb()) : null);
            systemMenuBuildVO.setIsKeepAlive(menu.getIsKeepAlive() != null ? CommonStatusEnum.ENABLE.getStatus().equals(menu.getIsKeepAlive()) : null);
            systemMenuBuildVO.setIsAffix(menu.getIsAffix() != null ? CommonStatusEnum.ENABLE.getStatus().equals(menu.getIsAffix()) : null);
            // 如果菜单是顶级菜单，没有目录，则特殊处理，保持加载 Layout 布局
            if (systemMenuBuildVO.getType().equals(MenuTypeEnum.MENU.getCode())
                    && (systemMenuBuildVO.getParentId() == null
                    || GlobalConstant.MENU_ROOT.equals(systemMenuBuildVO.getParentId()))) {
                SystemMenuBuildVO childSystemMenuBuildVO = BeanUtil.toBeanIgnoreError(systemMenuBuildVO, SystemMenuBuildVO.class);
                childSystemMenuBuildVO.setPath("");
                systemMenuBuildVO.setChildren(Collections.singletonList(childSystemMenuBuildVO));
                systemMenuBuildVO
                        .setComponent("Layout")
                        .setName(null)
                        .setAlwaysShow(false)
                        .setIsIframe(null)
                        .setIsBreadcrumb(null)
                        .setIsKeepAlive(null)
                        .setIsAffix(null)
                        .setPermission(null);
            }
            treeNodeMap.put(menu.getId(), systemMenuBuildVO);
        });
        // 处理父子关系
        treeNodeMap.values().stream().filter(node -> node.getParentId() != null && !GlobalConstant.MENU_ROOT.equals(node.getParentId())).forEach(childNode -> {
            // 获得父节点
            SystemMenuBuildVO parentNode = treeNodeMap.get(childNode.getParentId());
            if (parentNode == null) {
                log.error("[buildRouterTree][resource({}) 找不到父资源({})]",
                        childNode.getId(), childNode.getParentId());
                return;
            }
            // 将自己添加到父节点中
            if (parentNode.getChildren() == null) {
                parentNode.setChildren(new ArrayList<>());
            }
            parentNode.getChildren().add(childNode);
        });
        // 获得到所有的根节点
        return CollectionUtils.filterList(treeNodeMap.values(), node -> node.getParentId() == null || GlobalConstant.MENU_ROOT.equals(node.getParentId()));
    }

    @Override
    public SystemMenu meGetById(Serializable id) {
        return this.getById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void meAdd(SystemMenuSaveReqDTO systemMenuSaveReqDTO) {
        // 在新增时判断 id 在数据库中是否存在，存在则抛出异常
        MybatisPlusUtils.validColumnValueIfExistOfAdd(
                this, SystemMenu::getId, systemMenuSaveReqDTO.getId(), "菜单ID 已存在"
        );
        // 校验父菜单存在
        validParentMenu(systemMenuSaveReqDTO);
        // 判断 菜单名称 是否重复
        MybatisPlusUtils.validColumnValueIfExistOfAdd(
                this, SystemMenu::getTitle, systemMenuSaveReqDTO.getTitle(), "菜单名称 已存在"
        );
        // 判断 路由名称 是否重复
        MybatisPlusUtils.validColumnValueIfExistOfAdd(
                this, SystemMenu::getName, systemMenuSaveReqDTO.getName(), "路由名称 已存在"
        );
        meInitSave(systemMenuSaveReqDTO);
        // 添加数据
        LocalDateTime currentDate = DateUtils.getCurrentDate();
        Long currentUserId = LoginUserContextHolder.getCurrentUserId();
        SystemMenu systemMenu = BeanUtil.toBean(systemMenuSaveReqDTO, SystemMenu.class)
                .setId(null)
                .setCreator(currentUserId)
                .setCreateTime(currentDate)
                .setUpdater(currentUserId)
                .setUpdateTime(currentDate);
        this.save(systemMenu);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void meUpdate(SystemMenuSaveReqDTO systemMenuSaveReqDTO) {
        // 在修改时判断 id 在数据库中是否存在，不在则抛出异常
        SystemMenu oldSystemMenu = this.getById(systemMenuSaveReqDTO.getId());
        if (oldSystemMenu == null) {
            throw new BusinessException(ErrorCodeEnum.UPDATE_ERROR, "菜单ID 不存在");
        }
        // 校验父菜单存在
        validParentMenu(systemMenuSaveReqDTO);
        // 判断 菜单名称 是否重复
        MybatisPlusUtils.validColumnValueIfExistOfUpdate(
                this, SystemMenu::getTitle, systemMenuSaveReqDTO.getTitle(),
                systemMenu -> !systemMenu.getId().equals(systemMenuSaveReqDTO.getId()), "菜单名称 已存在"
        );
        // 判断 路由名称 是否重复
        MybatisPlusUtils.validColumnValueIfExistOfUpdate(
                this, SystemMenu::getName, systemMenuSaveReqDTO.getName(),
                systemMenu -> !systemMenu.getId().equals(systemMenuSaveReqDTO.getId()), "路由名称 已存在"
        );
        meInitSave(systemMenuSaveReqDTO);
        // 更新数据
        LocalDateTime currentDate = DateUtils.getCurrentDate();
        Long currentUserId = LoginUserContextHolder.getCurrentUserId();
        LambdaUpdateWrapperX<SystemMenu> updateWrapperX = new LambdaUpdateWrapperX<>();
        updateWrapperX
                .eq(SystemMenu::getId, systemMenuSaveReqDTO.getId())
                .set(SystemMenu::getParentId, systemMenuSaveReqDTO.getParentId())
                .set(SystemMenu::getTitle, systemMenuSaveReqDTO.getTitle())
                .set(SystemMenu::getType, systemMenuSaveReqDTO.getType())
                .set(SystemMenu::getSort, systemMenuSaveReqDTO.getSort())
                .set(SystemMenu::getPath, systemMenuSaveReqDTO.getPath())
                .set(SystemMenu::getName, systemMenuSaveReqDTO.getName())
                .set(SystemMenu::getComponent, systemMenuSaveReqDTO.getComponent())
                .set(SystemMenu::getHidden, systemMenuSaveReqDTO.getHidden())
                .set(SystemMenu::getIcon, systemMenuSaveReqDTO.getIcon())
                .set(SystemMenu::getAlwaysShow, systemMenuSaveReqDTO.getAlwaysShow())
                .set(SystemMenu::getIsIframe, systemMenuSaveReqDTO.getIsIframe())
                .set(SystemMenu::getIsBreadcrumb, systemMenuSaveReqDTO.getIsBreadcrumb())
                .set(SystemMenu::getIsKeepAlive, systemMenuSaveReqDTO.getIsKeepAlive())
                .set(SystemMenu::getPermission, systemMenuSaveReqDTO.getPermission())
                .set(SystemMenu::getIsAffix, systemMenuSaveReqDTO.getIsAffix())
                .set(SystemMenu::getUpdater, currentUserId)
                .set(SystemMenu::getUpdateTime, currentDate);
        this.update(updateWrapperX);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void meDel(Set<Long> ids) {
        if (CollUtil.isNotEmpty(ids)) {
            // 批量删除 RoleMenu 关联表数据
            systemRoleMenuService.meDelByMenuIds(ids);
            this.removeBatchByIds(ids);
        }
    }

    @Override
    public Set<SystemMenu> meGetAllChildMenus(Set<Long> ids) {
        if (CollUtil.isEmpty(ids)) {
            return Collections.emptySet();
        }
        List<SystemMenu> currentList = MybatisPlusUtils.selectListByColumnList(this, SystemMenu::getId, ids);
        Set<SystemMenu> menuSet = new HashSet<>(currentList);
        List<SystemMenu> childList = MybatisPlusUtils.selectListByColumnList(this, SystemMenu::getParentId, ids);
        Set<Long> childIds = CollectionUtils.convertSet(childList, SystemMenu::getId);
        if (CollUtil.isNotEmpty(childIds)) {
            menuSet.addAll(meGetAllChildMenus(childIds));
        }
        return menuSet;
    }

    /**
     * 校验父菜单是否合法
     *
     * @param systemMenuSaveReqDTO 当前菜单
     */
    private void validParentMenu(SystemMenuSaveReqDTO systemMenuSaveReqDTO) {
        Long parentId = systemMenuSaveReqDTO.getParentId();
        // 如果是根节点直接返回
        if (parentId == null || GlobalConstant.MENU_ROOT.equals(parentId)) {
            // 如果当前类型是按钮，则不合法
            if (MenuTypeEnum.BUTTON.getCode().equals(systemMenuSaveReqDTO.getType())) {
                throw new BusinessException(ErrorCodeEnum.ADD_ERROR, "按钮类型 不能设置为根节点");
            }
            return;
        }
        SystemMenu parentMenu = this.getById(parentId);
        // 父菜单不存在
        if (parentMenu == null) {
            throw new BusinessException(ErrorCodeEnum.ADD_ERROR, "父菜单 不存在");
        }
        // 不能设置自己为父菜单
        if (parentId.equals(systemMenuSaveReqDTO.getId())) {
            throw new BusinessException(ErrorCodeEnum.ADD_ERROR, "父菜单不能设置为自己");
        }
        // 父菜单必须是目录或者菜单类型
        if (!MenuTypeEnum.DIR.getCode().equals(parentMenu.getType())
                && !MenuTypeEnum.MENU.getCode().equals(parentMenu.getType())) {
            throw new BusinessException(ErrorCodeEnum.ADD_ERROR, "父菜单必须是目录或者菜单类型");
        }
        // 如果当前按钮，则父必须是菜单
        if (MenuTypeEnum.BUTTON.getCode().equals(systemMenuSaveReqDTO.getType())) {
            if (!MenuTypeEnum.MENU.getCode().equals(parentMenu.getType())) {
                throw new BusinessException(ErrorCodeEnum.ADD_ERROR, "按钮类型 父菜单必须是菜单类型");
            }
        }
    }

    private void meInitSave(SystemMenuSaveReqDTO systemMenuSaveReqDTO) {
        // 如果当前菜单是按钮类型
        if (MenuTypeEnum.BUTTON.getCode().equals(systemMenuSaveReqDTO.getType())) {
            systemMenuSaveReqDTO
                    .setPath(null)
                    .setName(null)
                    .setComponent(null)
                    .setHidden(null)
                    .setIcon(null)
                    .setAlwaysShow(null)
                    .setIsIframe(null)
                    .setIsBreadcrumb(null)
                    .setIsKeepAlive(null)
                    .setIsAffix(null);
        }
        // 如果当前菜单是目录类型
        else if (MenuTypeEnum.DIR.getCode().equals(systemMenuSaveReqDTO.getType())) {
            systemMenuSaveReqDTO
                    .setName(null)
                    .setComponent(null)
                    .setIsIframe(null)
                    .setIsBreadcrumb(null)
                    .setIsKeepAlive(null)
                    .setIsAffix(null)
                    .setPermission(null);
        }
        // 如果当前的菜单是菜单类型
        else if (MenuTypeEnum.MENU.getCode().equals(systemMenuSaveReqDTO.getType())) {
            // 如果是外部链接
            if (systemMenuSaveReqDTO.getIsIframe() == null) {
                throw new BusinessException(ErrorCodeEnum.ADD_ERROR, "是否外部链接 不能为空");
            }
            if (CommonStatusEnum.ENABLE.getStatus().equals(systemMenuSaveReqDTO.getIsIframe())) {
                String HTTP_PRE = "http://";
                String HTTPS_PRE = "https://";
                if (!(systemMenuSaveReqDTO.getPath().toLowerCase().startsWith(HTTP_PRE) || systemMenuSaveReqDTO.getPath().toLowerCase().startsWith(HTTPS_PRE))) {
                    throw new BusinessException(ErrorCodeEnum.ADD_ERROR, "外链必须以http://或者https://开头");
                }
                systemMenuSaveReqDTO
                        .setName(null)
                        .setComponent(null)
                        .setAlwaysShow(null)
                        .setIsBreadcrumb(null)
                        .setIsKeepAlive(null)
                        .setIsAffix(null)
                        .setPermission(null);
            } else {
                systemMenuSaveReqDTO
                        .setAlwaysShow(null);
            }
        }
    }
}
