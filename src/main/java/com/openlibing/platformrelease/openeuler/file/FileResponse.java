package com.openlibing.platformrelease.openeuler.file;

import org.springframework.core.io.ByteArrayResource;

import java.util.Objects;

/**
 * file结果参数体
 *
 * @author jrsgxtc
 * @since 2023/3/14
 */
public class FileResponse extends ByteArrayResource {
    private String filename;

    /**
     * 结果参数返回
     *
     * @param byteArray   byteArray
     * @param description 描述
     */
    public FileResponse(byte[] byteArray, String description) {
        super(byteArray, description);
        this.filename = description;
    }

    /**
     * 得到文件名
     *
     * @return String
     */
    @Override
    public String getFilename() {
        return Objects.isNull(this.filename) ? "xxx.xlsx" : this.filename;
    }
}
