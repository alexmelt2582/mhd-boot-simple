package com.mhd.interview.common.constant;

/**
 * @author zhao-hao-dong
 **/
public interface GlobalConstant {
    /**
     * 当用户不存在，或者执行定时任务时，设置系统用户
     */
    Long SYSTEM_USER = -1L;
    /**
     * 超级管理员用户
     */
    Long ADMIN_USER = 1L;
    /**
     * 菜单根节点
     */
    Long MENU_ROOT = 0L;
    /**
     * request 请求中存储登录信息的 key
     */
    String LOGIN_MAP_KEY = "login_user_key";
    /**
     * 添加批次数据的大小
     */
    int ADD_BATCH_SIZE = 1000;
    /**
     * 删除批次数据的大小
     */
    int DEL_BATCH_SIZE = 1000;
}
