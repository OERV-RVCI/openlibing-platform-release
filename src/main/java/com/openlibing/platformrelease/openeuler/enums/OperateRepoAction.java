package com.openlibing.platformrelease.openeuler.enums;

import java.util.ArrayList;
import java.util.List;

/**
 * jenkins job 操作测试repo源 参数action的取值
 *
 * @author jrsgxtc
 * @since 2022/12/1
 */
public class OperateRepoAction {
    /**
     * 创建或更新repo源
     */
    public static final String CREATE_OR_UPDATE = "create_or_update";

    /**
     * 创建repo源
     */
    public static final String CREATE = "create";

    /**
     * 更新repo源
     */
    public static final String UPDATE = "update";

    /**
     * 删除repo源
     */
    public static final String DELETE = "delete";

    /**
     * 删除repo源中具体的rpm包
     */
    public static final String DEL_PKG_RPM = "del_pkg_rpm";

    /**
     * 删除repo源中所有的rpm包，及创建的目录
     */
    public static final String DEL_UPDATE_DIR = "del_update_dir";

    private OperateRepoAction() {
        throw new IllegalStateException("enums class");
    }

    public static List<String> getOperateRepoActionList() {
        List<String> operateRepoActionList = new ArrayList<>();
        operateRepoActionList.add(CREATE_OR_UPDATE);
        operateRepoActionList.add(CREATE);
        operateRepoActionList.add(UPDATE);
        operateRepoActionList.add(DELETE);
        operateRepoActionList.add(DEL_PKG_RPM);
        operateRepoActionList.add(DEL_UPDATE_DIR);
        return operateRepoActionList;
    }
}
