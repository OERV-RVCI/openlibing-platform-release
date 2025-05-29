package com.openlibing.platformrelease.business.dto.base;

import com.openlibing.platformrelease.business.validatedGroup.CommonGroups;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.hibernate.validator.constraints.Range;

import java.io.Serializable;


/**
 * 评审单评审项表
 *
 * @author lzl
 * @since 1.0.0 2025-05-27
 */
@Data
public class ReleaseFieldItemsReviewDTO implements Serializable {
    private static final long serialVersionUID = 1L;

	/**
	 * 主键ID
	 */
	@NotNull(message = "ID不能为空", groups = {CommonGroups.updateData.class})
	private Integer id;
	/**
	 * 项目ID
	 */
	private String projectId;
	/**
	 * 评审领域ID
	 */
	private Integer fieldId;
	/**
	 * 评审单ID
	 */
	private Integer reviewId;
	/**
	 * 评审项内容
	 */
	private String itemContent;
	/**
	 * 评审项状态（0：评审中，1：通过，2：驳回）
	 */
	@NotNull(message = "评审项状态不能为空")
	@Range(min = 0, max = 2, message = "评审项状态必须是0、1或2")
	private Integer itemStatus;
	/**
	 * 评审项意见
	 */
	@NotBlank(message = "评审项意见不能为空")
	private String itemComment;
	/**
	 * 评审人ID
	 */
	private String reviewerId;
	/**
	 * 评审人名称
	 */
	private String reviewerName;


}