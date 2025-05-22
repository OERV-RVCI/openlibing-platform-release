package com.openlibing.platformrelease.business.vo.config;

import lombok.Data;

import java.io.Serializable;


/**
 * 发布领域表
 *
 * @author lzl
 * @since 1.0.0 2025-05-22
 */
@Data
public class ReleaseFieldVo implements Serializable {
    private static final long serialVersionUID = 1L;

	// 主键ID
	private Integer id;

	// 领域名称
	private String fieldName;


}