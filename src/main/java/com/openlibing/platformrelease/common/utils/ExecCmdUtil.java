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
        log.info("cmd: {}", cmd);
        Process process = Runtime.getRuntime().exec(cmd);
        try (BufferedInputStream bis = new BufferedInputStream(process.getInputStream());
             InputStreamReader sReader = new InputStreamReader(bis, StandardCharsets.UTF_8);
             BufferedReader bReader = new BufferedReader(sReader)) {
            /* 为"错误输出流"单独开一个线程读取之,否则会造成标准输出流的阻塞 */
            Thread t = new Thread(new InputStreamRunnable(process.getErrorStream(), "ErrorStream"));
            t.setUncaughtExceptionHandler((tr, ex) -> log.error("{} : {}", tr.getName(), ex.getMessage()));
            t.start();
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = bReader.readLine()) != null) {
                sb.append(line);
                sb.append(System.lineSeparator());
            }
            bReader.close();
            process.destroy();
            log.info("output: {}", sb);
            return sb.toString();
        } catch (Exception e) {
            log.error("errInfo is {}", e.getMessage());
            return null;
        }
    }

}
