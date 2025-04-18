package com.openlibing.platformrelease.business.vo.config;

import lombok.Data;

import java.io.Serializable;


/**
 * 仓库Vo
 *
 * @author lzl
 * @since 1.0.0 2025-03-18
 */
@Data
public class UserVo implements Serializable {

	// 用户ID
	private String userId;

	// 用户名称
	private String userName;

}