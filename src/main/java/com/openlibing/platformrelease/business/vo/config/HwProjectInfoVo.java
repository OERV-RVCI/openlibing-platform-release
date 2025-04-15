package com.openlibing.platformrelease.business.vo.config;

import lombok.Data;

import java.io.Serializable;


/**
 * 项目信息Vo
 *
 * @author lzl
 * @since 1.0.0 2025-03-18
 */
@Data
public class HwProjectInfoVo implements Serializable {

	private String ak;
	private String sk;
	private String region;

}