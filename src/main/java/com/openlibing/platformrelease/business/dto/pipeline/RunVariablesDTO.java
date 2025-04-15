package com.openlibing.platformrelease.business.dto.pipeline;

import lombok.Data;

import java.util.List;

/**
 * 流水线运行变量DTO类
 */
@Data
public class RunVariablesDTO {

    /**
     * 变量名称
     * 描述变量的标识名称
     */
    private String name;

    /**
     * 变量序列
     * 用于标识变量的唯一序列号
     */
    private String sequence;

    /**
     * 变量类型
     * 描述变量的类别，如字符串、数字等
     */
    private String type;

    /**
     * 变量值
     * 存储变量的具体数值
     */
    private String value;

    /**
     * 是否是秘密变量
     * 表示变量是否被标记为秘密，秘密变量在某些场合下不会被直接展示
     */
    private Boolean is_secret;

    /**
     * 变量描述
     * 提供变量的详细描述信息，便于理解变量的用途和含义
     */
    private String description;

    /**
     * 是否是运行时变量
     * 表示变量是否在运行时动态生成
     */
    private String is_runtime;

    /**
     * 变量限制
     * 列出变量可能受到的限制条件，如特定的取值范围或格式要求
     */
    private List<String> limits;

    /**
     * 是否重置
     * 表示变量在特定情况下是否会被重置到默认值
     */
    private Boolean is_reset;

    /**
     * 最新值
     * 记录变量的最新数值，可能与变量值字段有所不同，视具体场景而定
     */
    private String latest_value;

    /**
     * 是否必需
     * 表示变量是否是必需的，如果为真，则该变量在使用时必须提供
     */
    private Boolean required;

    /**
     * 变量组名称
     * 变量所属的组的名称，用于对变量进行分类管理
     */
    private String variableGroupName;
    /**
     * 是否严格
     * 华为云要求参数
     */
    private Boolean is_strict;
}