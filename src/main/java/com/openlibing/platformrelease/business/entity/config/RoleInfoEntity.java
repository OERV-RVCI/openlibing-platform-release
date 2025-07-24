package com.openlibing.platformrelease.business.entity.config;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * @description 角色信息
 * @since: 2024/10/24 10:02
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class RoleInfoEntity implements Serializable {
    /**
     * 主键
     */
    private Integer id;

    /**
     * 角色;示例：PM，不区分大小写，保持唯一性
     */
    private String role;

    /**
     * 描述;示例：项目经理
     */
    private String roleName;

    /**
     * 类型;项目角色/产品角色/系统角色/通用（普通用户）
     */
    private String type;

    /**
     * 默认角色，不允许删除
     */
    private String isDefault;

    /**
     * 创建时间
     */
    private String createTime;

    /**
     * 创建人
     */
    private String createBy;

    /**
     * 更新时间
     */
    private String updateTime;

    /**
     * 更新人
     */
    private String updateBy;

    /**
     * 可访问的菜单权限
     */
    private List<Integer> menuIds;
}
