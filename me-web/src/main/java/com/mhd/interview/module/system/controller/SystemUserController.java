package com.mhd.interview.module.system.controller;

import cn.hutool.core.bean.BeanUtil;
import com.mhd.interview.common.responsedata.*;
import lombok.RequiredArgsConstructor;
import com.mhd.interview.common.util.collection.CollectionUtils;
import com.mhd.interview.common.util.validation.group.AddGroup;
import com.mhd.interview.common.util.validation.group.UpdateGroup;
import com.mhd.interview.common.util.validation.inarray.InArray;
import com.mhd.interview.operatelog.core.annotation.OperateLog;
import com.mhd.interview.operatelog.core.enums.OperateTypeEnum;
import com.mhd.interview.common.enums.CommonStatusEnum;
import com.mhd.interview.module.system.entity.SystemUser;
import com.mhd.interview.module.system.entity.SystemUserRole;
import com.mhd.interview.module.system.model.user.SystemUserQueryReqDTO;
import com.mhd.interview.module.system.model.user.SystemUserSaveReqDTO;
import com.mhd.interview.module.system.model.user.SystemUserVO;
import com.mhd.interview.module.system.service.SystemUserRoleService;
import com.mhd.interview.module.system.service.SystemUserService;
import com.mhd.interview.properties.LoginProperties;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.Set;

/**
 * @author zhao-hao-dong
 **/
@RestController
@RequestMapping("/api/system/user")
@Validated
@RequiredArgsConstructor
public class SystemUserController {
    private final SystemUserService systemUserService;
    private final LoginProperties loginProperties;
    private final SystemUserRoleService systemUserRoleService;

    /**
     * 分页查询
     */
    @GetMapping("/page")
    public PageResponse<SystemUserVO> page(@Valid PageParam pageParam, @Valid SystemUserQueryReqDTO queryReqDTO) {
        PageResponse<SystemUser> systemUserList = systemUserService.meGetPage(pageParam, queryReqDTO);
        List<SystemUserVO> systemUserVOList = BeanUtil.copyToList(systemUserList.getList(), SystemUserVO.class);
        return PageResultUtils.success(systemUserVOList, systemUserList.getTotal());
    }

    /**
     * 查询单个数据
     */
    @GetMapping("/get")
    public BaseResponse<SystemUserVO> get(@NotNull(message = "ID不能为空") Long id) {
        SystemUser systemUser = systemUserService.meGetById(id);
        SystemUserVO systemUserVO = BeanUtil.toBean(systemUser, SystemUserVO.class);
        List<SystemUserRole> systemUserRoles = systemUserRoleService.meGetListByUserId(id);
        Set<Long> roleIds = CollectionUtils.convertSet(systemUserRoles, SystemUserRole::getRoleId);
        systemUserVO.setRoles(roleIds);
        return BaseResultUtils.successOfData(systemUserVO);
    }

    /**
     * 新增
     */
    @PostMapping("/create")
    @OperateLog(module = "用户管理", description = "新增用户", type = OperateTypeEnum.CREATE)
    public BaseResponse<Object> create(@Validated(AddGroup.class) @RequestBody SystemUserSaveReqDTO saveReqDTO) {
        systemUserService.meAdd(saveReqDTO);
        return BaseResultUtils.success();
    }

    /**
     * 修改
     */
    @PutMapping("/update")
    @OperateLog(module = "用户管理", description = "修改用户", type = OperateTypeEnum.UPDATE)
    public BaseResponse<Object> update(@Validated(UpdateGroup.class) @RequestBody SystemUserSaveReqDTO saveReqDTO) {
        systemUserService.meUpdate(saveReqDTO);
        return BaseResultUtils.success();
    }

    /**
     * 删除
     */
    @DeleteMapping("/delete")
    @OperateLog(module = "用户管理", description = "删除用户", type = OperateTypeEnum.DELETE)
    public BaseResponse<Object> delete(@NotEmpty(message = "ID不能为空") @RequestBody Set<Long> ids) {
        systemUserService.meDel(ids);
        return BaseResultUtils.success();
    }

    /**
     * 修改头像
     */
    @PostMapping("/avatar")
    @OperateLog(module = "用户管理", description = "修改头像", type = OperateTypeEnum.UPDATE)
    public BaseResponse<Object> uploadImg(
            @NotNull(message = "文件不能为空")
            @RequestParam("file") MultipartFile imgFile) {
        systemUserService.meUpdateAvatar(imgFile);
        return BaseResultUtils.success();
    }

    /**
     * 修改密码
     */
    @PostMapping("/updatePass")
    @OperateLog(module = "用户管理", description = "修改密码", type = OperateTypeEnum.UPDATE)
    public BaseResponse<Object> updatePass(@NotBlank(message = "旧密码不能为空") @RequestParam("oldPass") String oldPass,
                                           @NotBlank(message = "新密码不能为空") @RequestParam("newPass") String newPass) {
        String decryptOldPass = loginProperties.getDecryptPassword(oldPass);
        String decryptNewPass = loginProperties.getDecryptPassword(newPass);
        systemUserService.meUpdatePass(decryptOldPass, decryptNewPass);
        return BaseResultUtils.success();
    }

    /**
     * 重置密码
     */
    @PostMapping(value = "/resetPwd")
    @OperateLog(module = "用户管理", description = "重置密码", type = OperateTypeEnum.UPDATE)
    public BaseResponse<Object> resetPwd(@NotEmpty(message = "ID不能为空") @RequestBody Set<Long> ids) {
        systemUserService.meResetPwd(ids);
        return BaseResultUtils.success();
    }

    /**
     * 修改状态
     */
    @PostMapping(value = "/status")
    @OperateLog(module = "用户管理", description = "修改状态", type = OperateTypeEnum.UPDATE)
    public BaseResponse<Object> status(@NotNull(message = "ID不能为空") @RequestParam(value = "id") Long id,
                                       @NotNull(message = "状态不能为空")
                                       @InArray(arrayClass = CommonStatusEnum.class, message = "状态不合法")
                                       @RequestParam Integer status) {
        systemUserService.meUpdateStatus(id, status);
        return BaseResultUtils.success();
    }
}
