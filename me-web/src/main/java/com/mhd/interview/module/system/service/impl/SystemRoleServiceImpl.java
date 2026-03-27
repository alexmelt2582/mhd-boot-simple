package com.mhd.interview.module.system.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import com.mhd.interview.common.enums.ErrorCodeEnum;
import com.mhd.interview.common.exception.BusinessException;
import com.mhd.interview.common.responsedata.PageParam;
import com.mhd.interview.common.responsedata.PageResponse;
import com.mhd.interview.common.responsedata.PageResultUtils;
import com.mhd.interview.common.util.date.DateUtils;
import com.mhd.interview.common.util.mybatis.LambdaQueryWrapperX;
import com.mhd.interview.common.util.mybatis.LambdaUpdateWrapperX;
import com.mhd.interview.common.util.mybatis.MybatisPlusUtils;
import com.mhd.interview.common.util.validation.ValidationUtils;
import com.mhd.interview.common.util.validation.group.AddGroup;
import com.mhd.interview.common.util.validation.group.UpdateGroup;
import com.mhd.interview.common.constant.GlobalConstant;
import com.mhd.interview.holder.LoginUserContextHolder;
import com.mhd.interview.module.system.entity.SystemRole;
import com.mhd.interview.module.system.entity.SystemUserRole;
import com.mhd.interview.module.system.mapper.SystemRoleMapper;
import com.mhd.interview.module.system.model.role.SystemRoleQueryReqDTO;
import com.mhd.interview.module.system.model.role.SystemRoleSaveReqDTO;
import com.mhd.interview.module.system.service.SystemRoleMenuService;
import com.mhd.interview.module.system.service.SystemRoleService;
import com.mhd.interview.module.system.service.SystemUserRoleService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.validation.Validator;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

/**
 * @author zhao-hao-dong
 **/
@Service
@RequiredArgsConstructor
public class SystemRoleServiceImpl extends ServiceImpl<SystemRoleMapper, SystemRole>
        implements SystemRoleService {
    private final Validator validator;
    private final SystemUserRoleService systemUserRoleService;
    private final SystemRoleMenuService systemRoleMenuService;

    @Override
    public PageResponse<SystemRole> meGetPage(PageParam pageParam, SystemRoleQueryReqDTO queryReqDTO) {
        if (pageParam == null && queryReqDTO == null) {
            throw new BusinessException(ErrorCodeEnum.SELECT_ERROR, "查询参数不能为空");
        }
        ValidationUtils.validate(validator, pageParam);
        ValidationUtils.validate(validator, queryReqDTO);
        Page<SystemRole> mpPage = MybatisPlusUtils.buildPage(pageParam, queryReqDTO);
        LambdaQueryWrapperX<SystemRole> queryWrapperX = new LambdaQueryWrapperX<>();
        queryWrapperX
                .likeIfPresent(SystemRole::getName, queryReqDTO.getName());
        Page<SystemRole> page = this.page(mpPage, queryWrapperX);
        return PageResultUtils.success(page.getRecords(), page.getTotal());
    }

    @Override
    public List<SystemRole> meGetList(SystemRoleQueryReqDTO queryReqDTO) {
        if (queryReqDTO == null) {
            return this.list();
        } else {
            ValidationUtils.validate(validator, queryReqDTO);
            LambdaQueryWrapperX<SystemRole> queryWrapperX = new LambdaQueryWrapperX<>();
            queryWrapperX
                    .likeIfPresent(SystemRole::getName, queryReqDTO.getName());
            return this.list(queryWrapperX);
        }
    }

    @Override
    public SystemRole meGetById(Serializable id) {
        if (id == null) {
            throw new BusinessException(ErrorCodeEnum.SELECT_ERROR, "ID不能为空");
        }
        return this.getById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void meAdd(SystemRoleSaveReqDTO saveReqDTO) {
        if (saveReqDTO == null) {
            throw new BusinessException(ErrorCodeEnum.ADD_ERROR, "新增参数不能为空");
        }
        ValidationUtils.validateByGroup(validator, saveReqDTO, AddGroup.class);
        // 判断 name 是否重复
        MybatisPlusUtils.validColumnValueIfExistOfAdd(
                this, SystemRole::getName, saveReqDTO.getName(), "角色名称 已存在"
        );
        // 添加数据
        LocalDateTime currentDate = DateUtils.getCurrentDate();
        Long currentUserId = LoginUserContextHolder.getCurrentUserId();
        SystemRole systemRole = BeanUtil.toBean(saveReqDTO, SystemRole.class)
                .setId(null)
                .setCreator(currentUserId)
                .setCreateTime(currentDate)
                .setUpdater(currentUserId)
                .setUpdateTime(currentDate);
        this.save(systemRole);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void meUpdate(SystemRoleSaveReqDTO saveReqDTO) {
        if (saveReqDTO == null) {
            throw new BusinessException(ErrorCodeEnum.UPDATE_ERROR, "更新参数不能为空");
        }
        ValidationUtils.validateByGroup(validator, saveReqDTO, UpdateGroup.class);
        // 判断 ID 是否存在
        validatePrimaryExist(saveReqDTO.getId());
        // 判断 name 是否重复
        MybatisPlusUtils.validColumnValueIfExistOfUpdate(
                this, SystemRole::getName, saveReqDTO.getName(),
                systemRole -> !systemRole.getId().equals(saveReqDTO.getId()), "角色名称 已存在"
        );
        // 更新数据
        LocalDateTime currentDate = DateUtils.getCurrentDate();
        Long currentUserId = LoginUserContextHolder.getCurrentUserId();
        LambdaUpdateWrapperX<SystemRole> updateWrapper = new LambdaUpdateWrapperX<SystemRole>()
                .eq(SystemRole::getId, saveReqDTO.getId())
                .setIfPresent(SystemRole::getName, saveReqDTO.getName())
                .set(SystemRole::getUpdater, currentUserId)
                .set(SystemRole::getUpdateTime, currentDate);
        this.update(updateWrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void meDel(Set<Long> ids) {
        if (CollUtil.isEmpty(ids)) {
            throw new BusinessException(ErrorCodeEnum.UPDATE_ERROR, "ID不能为空");
        }
        for (Long id : ids) {
            // 判断当前 角色id 是否在 用户角色表 中，存在则不允许删除
            List<SystemUserRole> userRoleList = systemUserRoleService.meGetListByRoleId(id);
            if (CollUtil.isNotEmpty(userRoleList)) {
                throw new BusinessException(ErrorCodeEnum.DELETE_ERROR, "当前角色ID仍在使用，不允许删除");
            }
        }
        // 批量删除 RoleMenu 关联表数据
        systemRoleMenuService.meDelByRoleIds(ids);
        this.removeBatchByIds(ids);
    }

    /**
     * 验证主键 ID 是否存在
     *
     * @param id 主键 ID
     * @return SystemRole 实体
     */
    private SystemRole validatePrimaryExist(Long id) {
        if (id != null) {
            SystemRole tmpSystemRole = this.getById(id);
            if (tmpSystemRole != null) {
                return tmpSystemRole;
            }
        }
        throw new BusinessException(ErrorCodeEnum.UPDATE_ERROR, "ID 不存在");
    }
}
