package com.mhd.interview.module.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 系统-菜单表
 *
 * @author zhao-hao-dong
 **/
@TableName(value = "system_menu")
@Data
public class SystemMenu implements Serializable {
    /**
     * 菜单ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 父菜单ID
     */
    @TableField(value = "parent_id")
    private Long parentId;

    /**
     * 菜单名称
     */
    @TableField(value = "title")
    private String title;

    /**
     * 菜单类型（0 目录 1 菜单 2 按钮）
     */
    @TableField(value = "type")
    private Integer type;

    /**
     * 显示顺序
     */
    @TableField(value = "sort")
    private Integer sort;

    /**
     * 路由地址
     */
    @TableField(value = "path")
    private String path;

    /**
     * 组件名称
     */
    @TableField(value = "name")
    private String name;

    /**
     * 组件路径
     */
    @TableField(value = "component")
    private String component;

    /**
     * 是否可见（0 隐藏 1 可见）
     */
    @TableField(value = "hidden")
    private Integer hidden;

    /**
     * 菜单图标
     */
    @TableField(value = "icon")
    private String icon;

    /**
     * 是否总是显示（0 显示 1 不显示，适用于只有一个子菜单时）
     */
    @TableField(value = "always_show")
    private Integer alwaysShow;

    /**
     * 是否外链（0 外链 1 不是外链）
     */
    @TableField(value = "is_iframe")
    private Integer isIframe;

    /**
     * 是否在面包屑显示（0 显示 1 不显示）
     */
    @TableField(value = "is_breadcrumb")
    private Integer isBreadcrumb;

    /**
     * 是否缓存（0 缓存 1 不缓存）
     */
    @TableField(value = "is_keep_alive")
    private Integer isKeepAlive;

    /**
     * 是否固定在标签页（0 固定 1 不固定）
     */
    @TableField(value = "is_affix")
    private Integer isAffix;

    /**
     * 权限标识
     */
    @TableField(value = "permission")
    private String permission;

    /**
     * 创建者
     */
    @TableField(value = "creator")
    private Long creator;

    /**
     * 创建时间
     */
    @TableField(value = "create_time")
    private LocalDateTime createTime;

    /**
     * 更新者
     */
    @TableField(value = "updater")
    private Long updater;

    /**
     * 更新时间
     */
    @TableField(value = "update_time")
    private LocalDateTime updateTime;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}