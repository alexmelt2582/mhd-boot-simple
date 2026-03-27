package com.mhd.interview.module.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mhd.interview.common.responsedata.PageParam;
import com.mhd.interview.common.responsedata.PageResponse;
import com.mhd.interview.module.system.entity.SystemUser;
import com.mhd.interview.module.system.model.user.SystemUserQueryReqDTO;
import com.mhd.interview.module.system.model.user.SystemUserSaveReqDTO;
import org.springframework.web.multipart.MultipartFile;

import java.io.Serializable;
import java.util.Set;

/**
 * @author zhao-hao-dong
 **/
public interface SystemUserService extends IService<SystemUser> {
    /**
     * 分页查询
     */
    PageResponse<SystemUser> meGetPage(PageParam pageParam, SystemUserQueryReqDTO queryReqDTO);

    /**
     * 查询单个数据
     */
    SystemUser meGetById(Serializable id);

    /**
     * 新增
     */
    void meAdd(SystemUserSaveReqDTO saveReqDTO);

    /**
     * 修改
     */
    void meUpdate(SystemUserSaveReqDTO saveReqDTO);

    /**
     * 删除
     */
    void meDel(Set<Long> ids);

    /**
     * 修改登录信息
     */
    void meUpdateLoginInfo(Long id);

    /**
     * 重置密码
     */
    void meResetPwd(Set<Long> ids);

    /**
     * 修改密码
     */
    void meUpdatePass(String oldPass, String newPass);

    /**
     * 修改用户状态
     */
    void meUpdateStatus(Long id, Integer status);

    /**
     * 修改用户头像
     */
    void meUpdateAvatar(MultipartFile multipartFile);
}
