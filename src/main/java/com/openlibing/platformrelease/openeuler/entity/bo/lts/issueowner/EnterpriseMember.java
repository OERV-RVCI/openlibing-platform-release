package com.openlibing.platformrelease.openeuler.entity.bo.lts.issueowner;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author lidebin11
 * @date 2025/2/27 10:19
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
public class EnterpriseMember {

    /**
     * url
     */
    private String url;

    /**
     * active
     */
    private boolean active;

    /**
     * remark
     */
    private String remark;

    /**
     * role
     */
    private String role;

    /**
     * outsourced
     */
    private boolean outsourced;

    /**
     * enterprise
     */
    private Enterprise enterprise;

    /**
     * user
     */
    private User user;
}


