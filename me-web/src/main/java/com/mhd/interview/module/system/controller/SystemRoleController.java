package com.mhd.interview.module.system.controller;

import cn.hutool.core.bean.BeanUtil;
import com.mhd.interview.common.responsedata.*;
import com.mhd.interview.common.util.validation.group.AddGroup;
import com.mhd.interview.common.util.validation.group.UpdateGroup;
import com.mhd.interview.operatelog.core.annotation.OperateLog;
import com.mhd.interview.operatelog.core.enums.OperateTypeEnum;
import com.mhd.interview.module.system.entity.SystemRole;
import com.mhd.interview.module.system.model.role.SystemRoleQueryReqDTO;
import com.mhd.interview.module.system.model.role.SystemRoleSaveReqDTO;
import com.mhd.interview.module.system.model.role.SystemRoleVO;
import com.mhd.interview.module.system.service.SystemRoleMenuService;
import com.mhd.interview.module.system.service.SystemRoleService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.Set;

/**
 * @author zhao-hao-dong
 **/
@RestController
@RequestMapping("/api/system/role")
@Validated
public class SystemRoleController {
    @Resource
    private SystemRoleService systemRoleService;
    @Resource
    private SystemRoleMenuService systemRoleMenuService;

    /**
     * 查询所有列表
     */
    @GetMapping("/list")
    public BaseResponse<List<SystemRoleVO>> list(@Valid SystemRoleQueryReqDTO systemRoleQueryReqDTO) {
        List<SystemRole> systemRoleList = systemRoleService.meGetList(systemRoleQueryReqDTO);
        List<SystemRoleVO> systemRoleVOList = BeanUtil.copyToList(systemRoleList, SystemRoleVO.class);
        return BaseResultUtils.successOfData(systemRoleVOList);
    }

    /**
     * 分页查询
     */
    @GetMapping("/page")
    public PageResponse<SystemRoleVO> page(@Valid PageParam pageParam, @Valid SystemRoleQueryReqDTO systemRoleQueryReqDTO) {
        PageResponse<SystemRole> systemRoleList = systemRoleService.meGetPage(pageParam, systemRoleQueryReqDTO);
        List<SystemRoleVO> systemRoleVOList = BeanUtil.copyToList(systemRoleList.getList(), SystemRoleVO.class);
        return PageResultUtils.success(systemRoleVOList, systemRoleList.getTotal());

    }

    /**
     * 查询单个数据
     */
    @GetMapping("/get")
    public BaseResponse<SystemRoleVO> get(@NotNull(message = "ID不能为空") Long id) {
        SystemRole systemRole = systemRoleService.meGetById(id);
        SystemRoleVO systemRoleVO = BeanUtil.toBean(systemRole, SystemRoleVO.class);
        return BaseResultUtils.successOfData(systemRoleVO);
    }

    /**
     * 新增
     */
    @PostMapping("/create")
    @OperateLog(module = "角色管理", description = "新增角色", type = OperateTypeEnum.CREATE)
    public BaseResponse<Object> create(@Validated(AddGroup.class) @RequestBody SystemRoleSaveReqDTO systemRoleSaveReqDTO) {
        systemRoleService.meAdd(systemRoleSaveReqDTO);
        return BaseResultUtils.success();
    }

    /**
     * 修改
     */
    @PutMapping("/update")
    @OperateLog(module = "角色管理", description = "修改角色", type = OperateTypeEnum.UPDATE)
    public BaseResponse<Object> update(@Validated(UpdateGroup.class) @RequestBody SystemRoleSaveReqDTO systemRoleSaveReqDTO) {
        systemRoleService.meUpdate(systemRoleSaveReqDTO);
        return BaseResultUtils.success();
    }

    /**
     * 删除
     */
    @DeleteMapping("/delete")
    @OperateLog(module = "角色管理", description = "删除角色", type = OperateTypeEnum.DELETE)
    public BaseResponse<Object> delete(@NotEmpty(message = "ID不能为空") @RequestBody Set<Long> ids) {
        systemRoleService.meDel(ids);
        return BaseResultUtils.success();
    }

    /**
     * 分配菜单
     */
    @PostMapping("/assign-role-menu")
    @OperateLog(module = "角色管理", description = "分配菜单", type = OperateTypeEnum.UPDATE)
    public BaseResponse<Object> assignRoleMenu(@Validated(UpdateGroup.class) @RequestBody SystemRoleSaveReqDTO systemRoleSaveReqDTO) {
        systemRoleMenuService.meUpdateByRoleId(systemRoleSaveReqDTO.getId(), systemRoleSaveReqDTO.getMenuIds());
        return BaseResultUtils.success();
    }
}
