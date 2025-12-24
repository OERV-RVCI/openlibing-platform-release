package com.openlibing.platformrelease.common.utils;

import java.util.Locale;

/**
 * Linux命令注入校验
 */
public class LinuxCommandInjectCheck {
    private static final String[] INJECT_CHARACTER_LIST = {"|" , ";", "&", "$", ">", "<", "`",  "!",  "#", "(", ")", "{", "}", "\n", "\\" };

    /**
     * Linux命令注入校验
     * @param cmd cmd
     * @return check boolean
     */
    public static boolean checkCommand(String cmd){
        if (System.getProperty("os.name").toLowerCase(Locale.ROOT).contains("windows")) {
            return true;
        }
        if(cmd == null){
            return false;
        }

        for (String ch : INJECT_CHARACTER_LIST) {
            if(cmd.contains(ch)){
                return false;
            }
        }
        return true;
    }
}
