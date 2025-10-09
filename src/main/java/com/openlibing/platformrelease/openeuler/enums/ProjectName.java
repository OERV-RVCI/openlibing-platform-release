package com.openlibing.platformrelease.openeuler.enums;

/**
 * ProjectName
 *
 * @author jrsgxtc
 * @since 2023/2/10
 */
public class ProjectName {
    /**
     * openEuler社区
     */
    public static final String OPEN_EULER = "openeuler";

    /**
     * openGauss社区
     */
    public static final String OPEN_GAUSS = "opengauss";

    /**
     * mindSpore社区
     */
    public static final String MIND_SPORE = "mindspore";

    private ProjectName() {
        throw new IllegalStateException("enums class");
    }
}
