package com.mhd.interview.module.system.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import com.mhd.interview.common.enums.ErrorCodeEnum;
import com.mhd.interview.common.exception.BusinessException;
import com.mhd.interview.common.responsedata.PageParam;
import com.mhd.interview.common.responsedata.PageResponse;
import com.mhd.interview.common.responsedata.PageResultUtils;
import com.mhd.interview.common.util.collection.CollectionUtils;
import com.mhd.interview.common.util.date.DateUtils;
import com.mhd.interview.common.util.file.FileUtils;
import com.mhd.interview.common.util.ip.IpUtils;
import com.mhd.interview.common.util.mybatis.LambdaQueryWrapperX;
import com.mhd.interview.common.util.mybatis.LambdaUpdateWrapperX;
import com.mhd.interview.common.util.mybatis.MybatisPlusUtils;
import com.mhd.interview.common.util.validation.ValidationUtils;
import com.mhd.interview.common.util.validation.group.AddGroup;
import com.mhd.interview.common.util.validation.group.UpdateGroup;
import com.mhd.interview.common.constant.GlobalConstant;
import com.mhd.interview.common.constant.ImgConstant;
import com.mhd.interview.common.enums.CommonStatusEnum;
import com.mhd.interview.holder.LoginUserContextHolder;
import com.mhd.interview.module.system.entity.SystemUser;
import com.mhd.interview.module.system.mapper.SystemUserMapper;
import com.mhd.interview.module.system.model.user.SystemUserQueryReqDTO;
import com.mhd.interview.module.system.model.user.SystemUserSaveReqDTO;
import com.mhd.interview.module.system.service.SystemUserRoleService;
import com.mhd.interview.module.system.service.SystemUserService;
import com.mhd.interview.properties.LoginProperties;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.DigestUtils;
import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.Validator;
import java.io.Serializable;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

/**
 * @author zhao-hao-dong
 **/
@Service
public class SystemUserServiceImpl extends ServiceImpl<SystemUserMapper, SystemUser>
        implements SystemUserService {
    private static final String AVATAR_PREFIX = "user";
    @Resource
    private Validator validator;
    @Resource
    private LoginProperties loginProperties;
    @Resource
    private SystemUserRoleService systemUserRoleService;

    @Override
    public PageResponse<SystemUser> meGetPage(PageParam pageParam, SystemUserQueryReqDTO queryReqDTO) {
        if (pageParam == null && queryReqDTO == null) {
            throw new BusinessException(ErrorCodeEnum.SELECT_ERROR, "查询参数不能为空");
        }
        ValidationUtils.validate(validator, pageParam);
        ValidationUtils.validate(validator, queryReqDTO);
        Page<SystemUser> mpPage = MybatisPlusUtils.buildPage(pageParam, queryReqDTO);
        LambdaQueryWrapperX<SystemUser> queryWrapperX = new LambdaQueryWrapperX<>();
        queryWrapperX
                .likeIfPresent(SystemUser::getUsername, queryReqDTO.getUsername())
                .likeIfPresent(SystemUser::getNickName, queryReqDTO.getNickName())
                .likeIfPresent(SystemUser::getRemark, queryReqDTO.getRemark())
                .likeIfPresent(SystemUser::getEmail, queryReqDTO.getEmail())
                .likeIfPresent(SystemUser::getMobile, queryReqDTO.getMobile())
                .eqIfPresent(SystemUser::getGender, queryReqDTO.getGender())
                .eqIfPresent(SystemUser::getStatus, queryReqDTO.getStatus())
                .likeIfPresent(SystemUser::getLoginIp, queryReqDTO.getLoginIp());
        Page<SystemUser> page = this.page(mpPage, queryWrapperX);
        return PageResultUtils.success(page.getRecords(), page.getTotal());
    }

    @Override
    public SystemUser meGetById(Serializable id) {
        if (id == null) {
            throw new BusinessException(ErrorCodeEnum.SELECT_ERROR, "ID不能为空");
        }
        return this.getById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void meAdd(SystemUserSaveReqDTO saveReqDTO) {
        if (saveReqDTO == null) {
            throw new BusinessException(ErrorCodeEnum.ADD_ERROR, "新增参数不能为空");
        }
        ValidationUtils.validateByGroup(validator, saveReqDTO, AddGroup.class);
        // 判断用户名是否重复
        MybatisPlusUtils.validColumnValueIfExistOfAdd(
                this, SystemUser::getUsername, saveReqDTO.getUsername(),
                "用户名已存在");
        // 添加数据
        LocalDateTime currentDate = DateUtils.getCurrentDate();
        Long currentUserId = LoginUserContextHolder.getCurrentUserId();
        String encryptPassword = DigestUtils.md5DigestAsHex((loginProperties.getSalt() + loginProperties.getResetPassword()).getBytes());
        String suffix = FileUtils.getExtensionName(ImgConstant.DEFAULT_USER_AVATAR_PATH.toString());
        String fileName = FileUtils.generateUniqueName(AVATAR_PREFIX, suffix);
        Path filePath = ImgConstant.USER_AVATAR_PATH.resolve(fileName);
        FileUtils.copyFile(ImgConstant.DEFAULT_USER_AVATAR_PATH, filePath);
        SystemUser systemUser = BeanUtil.toBean(saveReqDTO, SystemUser.class)
                .setId(null)
                .setPassword(encryptPassword)
                .setAvatar(filePath.toString())
                .setStatus(CommonStatusEnum.ENABLE.getStatus())
                .setCreator(currentUserId)
                .setCreateTime(currentDate)
                .setUpdater(currentUserId)
                .setUpdateTime(currentDate);
        this.save(systemUser);
        // 添加用户角色关联表数据
        if (CollUtil.isNotEmpty(saveReqDTO.getRoles())) {
            systemUserRoleService.meAddByUserId(systemUser.getId(), saveReqDTO.getRoles());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void meUpdate(SystemUserSaveReqDTO saveReqDTO) {
        if (saveReqDTO == null) {
            throw new BusinessException(ErrorCodeEnum.UPDATE_ERROR, "更新参数不能为空");
        }
        ValidationUtils.validateByGroup(validator, saveReqDTO, UpdateGroup.class);
        // 判断 ID 是否存在
        validatePrimaryExist(saveReqDTO.getId());
        // 判断 username 是否重复
        MybatisPlusUtils.validColumnValueIfExistOfUpdate(
                this, SystemUser::getUsername, saveReqDTO.getUsername(),
                systemUser -> !systemUser.getId().equals(saveReqDTO.getId()), "用户名称已存在"
        );
        // 更新数据
        LocalDateTime currentDate = DateUtils.getCurrentDate();
        Long currentUserId = LoginUserContextHolder.getCurrentUserId();
        LambdaUpdateWrapperX<SystemUser> updateWrapperX = new LambdaUpdateWrapperX<>();
        updateWrapperX
                .eq(SystemUser::getId, saveReqDTO.getId())
                .setIfPresent(SystemUser::getUsername, saveReqDTO.getUsername())
                .set(SystemUser::getNickName, saveReqDTO.getNickName())
                .set(SystemUser::getMobile, saveReqDTO.getMobile())
                .set(SystemUser::getEmail, saveReqDTO.getEmail())
                .set(SystemUser::getGender, saveReqDTO.getGender())
                .set(SystemUser::getUpdater, currentUserId)
                .set(SystemUser::getUpdateTime, currentDate);
        this.update(updateWrapperX);
        // 更新用户权限关系
        if (CollUtil.isNotEmpty(saveReqDTO.getRoles())) {
            systemUserRoleService.meUpdateByUserId(saveReqDTO.getId(), saveReqDTO.getRoles());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void meDel(Set<Long> ids) {
        if (CollUtil.isEmpty(ids)) {
            throw new BusinessException(ErrorCodeEnum.UPDATE_ERROR, "ID不能为空");
        }
        List<SystemUser> dataList = MybatisPlusUtils.selectListByColumnList(this, SystemUser::getId, ids);
        CollectionUtils.convertSet(dataList, systemUser -> {
            if (StrUtil.isNotBlank(systemUser.getAvatar())) {
                return Paths.get(systemUser.getAvatar());
            }
            return null;
        }).forEach(FileUtils::deleteRelativeFile);
        this.removeBatchByIds(ids);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void meUpdateLoginInfo(Long id) {
        validatePrimaryExist(id);
        LambdaUpdateWrapperX<SystemUser> updateWrapper = new LambdaUpdateWrapperX<>();
        LocalDateTime currentDate = DateUtils.getCurrentDate();
        updateWrapper.eq(SystemUser::getId, id)
                .set(SystemUser::getLoginIp, IpUtils.getClientIp())
                .set(SystemUser::getLoginTime, currentDate)
                .set(SystemUser::getUpdateTime, currentDate);
        this.update(updateWrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void meResetPwd(Set<Long> ids) {
        if (CollUtil.isEmpty(ids)) {
            throw new BusinessException(ErrorCodeEnum.UPDATE_ERROR, "ID不能为空");
        }
        String encryptPassword = DigestUtils.md5DigestAsHex((loginProperties.getSalt() + loginProperties.getResetPassword()).getBytes());
        Long currentUserId = LoginUserContextHolder.getCurrentUserId();
        LambdaUpdateWrapperX<SystemUser> updateWrapperX = new LambdaUpdateWrapperX<>();
        updateWrapperX
                .in(SystemUser::getId, ids)
                .set(SystemUser::getPassword, encryptPassword)
                .set(SystemUser::getUpdater, currentUserId)
                .set(SystemUser::getUpdateTime, DateUtils.getCurrentDate());
        this.update(updateWrapperX);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void meUpdatePass(String oldPass, String newPass) {
        if (StrUtil.isBlank(oldPass) || StrUtil.isBlank(newPass)) {
            throw new BusinessException(ErrorCodeEnum.UPDATE_ERROR, "密码不能为空");
        }
        Long currentUserId = LoginUserContextHolder.getCurrentUserId();
        SystemUser oldSystemuser = validatePrimaryExist(currentUserId);
        String encryptOldPassword = DigestUtils.md5DigestAsHex((loginProperties.getSalt() + oldPass).getBytes());
        if (!oldSystemuser.getPassword().equals(encryptOldPassword)) {
            throw new BusinessException(ErrorCodeEnum.UPDATE_ERROR, "旧密码错误");
        }
        String encryptPassword = DigestUtils.md5DigestAsHex((loginProperties.getSalt() + newPass).getBytes());
        LambdaUpdateWrapperX<SystemUser> updateWrapperX = new LambdaUpdateWrapperX<>();
        updateWrapperX
                .eq(SystemUser::getId, currentUserId)
                .set(SystemUser::getPassword, encryptPassword)
                .set(SystemUser::getUpdater, currentUserId)
                .set(SystemUser::getUpdateTime, DateUtils.getCurrentDate());
        this.update(updateWrapperX);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void meUpdateStatus(Long id, Integer status) {
        validatePrimaryExist(id);
        if (!CommonStatusEnum.statusList.contains(status)) {
            throw new BusinessException(ErrorCodeEnum.UPDATE_ERROR, "状态值不合法");
        }
        Long currentUserId = LoginUserContextHolder.getCurrentUserId();
        // 不能修改当前用户状态
        assert currentUserId != null;
        if (currentUserId.equals(id)) {
            throw new BusinessException(ErrorCodeEnum.UPDATE_ERROR, "不能修改当前用户状态");
        }
        // 不能修改默认admin管理员状态
        if (GlobalConstant.ADMIN_USER.equals(id)) {
            throw new BusinessException(ErrorCodeEnum.UPDATE_ERROR, "不能修改默认admin管理员状态");
        }
        LambdaUpdateWrapperX<SystemUser> updateWrapperX = new LambdaUpdateWrapperX<>();
        updateWrapperX
                .eq(SystemUser::getId, id)
                .set(SystemUser::getStatus, status)
                .set(SystemUser::getUpdater, currentUserId)
                .set(SystemUser::getUpdateTime, DateUtils.getCurrentDate());
        this.update(updateWrapperX);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void meUpdateAvatar(MultipartFile multipartFile) {
        if (multipartFile == null || multipartFile.isEmpty()) {
            throw new BusinessException(ErrorCodeEnum.UPDATE_ERROR, "文件为空");
        }
        Long currentUserId = LoginUserContextHolder.getCurrentUserId();
        SystemUser oldSystemUser = validatePrimaryExist(currentUserId);
        String suffix = FileUtils.getExtensionName(multipartFile.getOriginalFilename());
        String fileName = FileUtils.generateUniqueName(AVATAR_PREFIX, suffix);
        Path filePath = ImgConstant.USER_AVATAR_PATH.resolve(fileName);
        FileUtils.upload(multipartFile, filePath);
        LambdaUpdateWrapperX<SystemUser> updateWrapperX = new LambdaUpdateWrapperX<>();
        updateWrapperX
                .eq(SystemUser::getId, currentUserId)
                .set(SystemUser::getAvatar, filePath.toString())
                .set(SystemUser::getUpdater, currentUserId)
                .set(SystemUser::getUpdateTime, DateUtils.getCurrentDate());
        this.update(updateWrapperX);
        if (StrUtil.isNotBlank(oldSystemUser.getAvatar())) {
            FileUtils.deleteRelativeFile(Paths.get(oldSystemUser.getAvatar()));
        }
    }

    /**
     * 验证主键 ID 是否存在
     *
     * @param id 主键 ID
     * @return SystemUser 实体
     */
    private SystemUser validatePrimaryExist(Long id) {
        if (id != null) {
            SystemUser tmpSystemUser = this.getById(id);
            if (tmpSystemUser != null) {
                return tmpSystemUser;
            }
        }
        throw new BusinessException(ErrorCodeEnum.UPDATE_ERROR, "ID 不存在");
    }
}
