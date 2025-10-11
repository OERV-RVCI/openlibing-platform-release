package com.openlibing.platformrelease.openeuler.entity.po;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.data.mongodb.core.mapping.Field;

/**
 * ReviewMaterialPO
 *
 * @author jrsgxtc
 * @since 2023/2/20
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class ReviewMaterialPO {
    @Field("_id")
    private String id;

    @Field("review_id")
    private String reviewId;

    @Field("material_name")
    private String materialName;

    @Field("material_url")
    private String materialUrl;
}
