package com.openlibing.platformrelease.common.utils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedInputStream;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

/**
 * 执行CMD命令
 */
public class ExecCmdUtil {

    private static final Logger log = LoggerFactory.getLogger(ExecCmdUtil.class);

    public static String executeCmdArray(String[] cmdArray) throws IOException {
        return executeCmd(String.join(" ", cmdArray));
    }

    public static String executeCmd(String cmd) throws IOException {
        Process process = Runtime.getRuntime().exec(cmd);
        try (BufferedInputStream bis = new BufferedInputStream(process.getInputStream());
             InputStreamReader sReader = new InputStreamReader(bis, StandardCharsets.UTF_8);
             BufferedReader bReader = new BufferedReader(sReader)) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = bReader.readLine()) != null) {
                sb.append(line);
                sb.append(System.lineSeparator());
            }
            bReader.close();
            process.destroy();
            return sb.toString();
        } catch (Exception e) {
            return null;
        }
    }

}
