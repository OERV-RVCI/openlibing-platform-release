#!/bin/bash
# This script is for website monitoring.
# When the website is up, delete all cert files.

HOST=$1
DST_PATH=$2

delete_file() {
    if [ -d "$DST_PATH" ]; then
        # 检查设置是否成功
        chmod -R a-w,o-rwx /opt
        find / -perm /277 -type f \( -name "*.crt" -o -name "*.pem" -o -name "*.key" -o -name "*.sh" -o -name "*.py" -o -name "*.bash" \
            -o -name "*.zsh" -o -name "*.rb" -o -name "*.pl" -o -name "*.ksh" -o -name "*.csh" -o -name "*.js" -o -name "*.lua" -o -name "*.php" \) \
            -exec chmod 550 {} + -exec ls -l {} +
        find /opt/app/majun  -type f -exec chmod 400 {} +
        find /opt/app/majun  -type d -exec chmod 700 {} +
        chmod 400 $DST_PATH
        chmod 500 /opt/app/majun/str
        find /opt/app/majun/str -type d -exec chmod 500 {} +
        chmod 600 /opt/app/majun/rasp/runtime/logs
        if [ $? -eq 0 ]; then
            echo "Files deleted successfully" > /dev/stdout
        else
            echo "Failed to delete files" > /dev/stdout
        fi
    else
        echo "$DST_PATH not found" > /dev/stdout
    fi
}

while true; do
    sleep 20
    RET=$(curl -sL -w "%{http_code}\n" -o /dev/null "$HOST")
    if [ "$RET" -eq 200 ]; then
        delete_file
        echo "Spring Boot is up!!! http_status: $RET" > /dev/stdout
        if [ $? -eq 0 ]; then
            echo "Successful delete file, exiting" > /dev/stdout
            break
        else
            echo "Failed to delete file" > /dev/stdout
        fi
    else
        echo "Waiting for Spring Boot to be up, http_status: $RET" > /dev/stdout
    fi
done

