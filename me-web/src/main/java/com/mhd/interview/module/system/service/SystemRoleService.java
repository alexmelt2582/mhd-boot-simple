package com.mhd.interview.module.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mhd.interview.common.responsedata.PageParam;
import com.mhd.interview.common.responsedata.PageResponse;
import com.mhd.interview.module.system.model.role.SystemRoleQueryReqDTO;
import com.mhd.interview.module.system.model.role.SystemRoleSaveReqDTO;
import com.mhd.interview.module.system.entity.SystemRole;

import java.io.Serializable;
import java.util.List;
import java.util.Set;

/**
 * @author zhao-hao-dong
 **/
public interface SystemRoleService extends IService<SystemRole> {
    /**
     * 分页查询列表
     */
    PageResponse<SystemRole> meGetPage(PageParam pageParam, SystemRoleQueryReqDTO systemRoleQueryReqDTO);

    /**
     * 查询所有数据
     */
    List<SystemRole> meGetList(SystemRoleQueryReqDTO systemRoleQueryReqDTO);

    /**
     * 查询单个数据
     */
    SystemRole meGetById(Serializable id);

    /**
     * 新增
     */
    void meAdd(SystemRoleSaveReqDTO systemRoleSaveReqDTO);

    /**
     * 修改
     */
    void meUpdate(SystemRoleSaveReqDTO systemRoleSaveReqDTO);

    /**
     * 删除
     */
    void meDel(Set<Long> ids);
}
