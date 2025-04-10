package com.openlibing.platformrelease.business.query;

import com.openlibing.platformrelease.common.page.BasePageReqVO;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDate;

/**
 * 评审单分页查询参数
 */
@Data
public class ReviewPageQuery extends BasePageReqVO {

    // 模板ID
    @NotBlank(message = "模板ID不能为空")
    private String templateId;

    // 仓库ID
    private Integer repoId;

    private LocalDate createTimeStart;

    private LocalDate createTimeEnd;

    /**
     * 在 createTimeEnd 上加一天
     */
    public void addOneDayToCreateTimeEnd() {
        if (this.createTimeEnd != null) {
            this.createTimeEnd = this.createTimeEnd.plusDays(1);
        }
    }

}
