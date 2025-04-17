package com.openlibing.platformrelease.business.dto.base;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;


/**
 * 发布评审病毒扫描详情表
 *
 * @author lzl
 * @since 1.0.0 2025-03-18
 */
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
public class ReleaseReviewVirusScanDTO implements Serializable {

	// 评审单ID
	private Integer reviewId;

	// 扫描详情
	private String scanDetails;

	// 扫描结果
	private String scanResult;

	// 文件名称
	private String fileName;

}