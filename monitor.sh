#!/bin/bash
# This script is for website monitoring.
# When the website is up, delete all cert files.

HOST=$1
DST_PATH=$2

delete_file() {
        # 检查设置是否成功
        echo "Soft limit for open files: $(ulimit -Sn)"
        echo "Found $DST_PATH" > /dev/stdout
        rm -rf /opt/app/openlibing/keys/*.crt
        rm -rf /opt/app/openlibing/*.sh
        rm -rf /opt/app/openlibing/*.log
        rm -rf /tmp
        rm -f /opt/app/openlibing/openlibing-platform-release-1.0-SNAPSHOT.jar
        echo "delete_file----------------chmod chown------------------" > /dev/stdout
        chmod -R a-w,o-rwx /opt
        find / -perm /277 -type f \( -name "*.crt" -o -name "*.pem" -o -name "*.key" -o -name "*.sh" -o -name "*.py" -o -name "*.bash" \
            -o -name "*.zsh" -o -name "*.rb" -o -name "*.pl" -o -name "*.ksh" -o -name "*.csh" -o -name "*.js" -o -name "*.lua" -o -name "*.php" \) \
            -exec chmod 550 {} + -exec ls -l {} +
        find /opt/app/openlibing  -type f -exec chmod 400 {} +
        find /opt/app/openlibing  -type d -exec chmod 700 {} +
        chmod 400 $DST_PATH
        chmod 500 /opt/app/openlibing/keys
        find /opt/app/openlibing/keys -type d -exec chmod 500 {} +
        find /home/openlibing -type f -exec chmod 400 {} +
        chmod 640 /var/spool/mail/openlibing
        chmod 600 /opt/app/openlibing/rasp/runtime/logs
}

while true; do
    sleep 20
    RET=$(curl -k -sL -w "%{http_code}\n" -o /dev/null "$HOST")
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
done &

# 处理权限修改的循环
while true; do
    sleep 30
    # /var/tmp 权限修改
    if [ "$(ls -A /var/tmp)" ]; then
        for file in /var/tmp/*; do
            if [ -f "$file" ] && [ $(stat -c "%a" "$file") -gt 400 ]; then
                chmod 400 "$file"
            fi
        done

        for file in /var/tmp/*.log; do
            if [ -f "$file" ] && [ $(stat -c "%a" "$file") -gt 400 ]; then
                chmod 600 "$file"
            fi
        done

        for dir in /var/tmp/*; do
            if [ -d "$dir" ] && [ $(stat -c "%a" "$dir") -gt 400 ]; then
                chmod 700 "$dir"
            fi
        done
    fi

    # /tmp 权限修改
    if [ "$(ls -A /tmp)" ]; then
        for file in /tmp/*; do
            if [ -f "$file" ] && [ $(stat -c "%a" "$file") -gt 400 ] && [ $(stat -c "%a" "$file") -ne 400 ]; then
                chmod 400 "$file"
            fi
        done

        for dir in /tmp/*; do
            if [ -d "$dir" ] && [ $(stat -c "%a" "$dir") -gt 700 ] && [ $(stat -c "%a" "$dir") -ne 700 ]; then
                chmod 700 "$dir"
            fi
        done
    fi

    # /home/openlibing 权限修改
    if [ "$(ls -A /home/openlibing)" ]; then
        for file in /home/openlibing/*; do
            if [ -f "$file" ] && [ $(stat -c "%a" "$file") -gt 400 ] && [ $(stat -c "%a" "$file") -ne 400 ]; then
                chmod 400 "$file"
            fi
        done

        for dir in /home/openlibing/*; do
            if [ -d "$dir" ] && [ $(stat -c "%a" "$dir") -gt 700 ] && [ $(stat -c "%a" "$dir") -ne 700 ]; then
                chmod 700 "$dir"
            fi
        done
    fi
done &

# 清理临时文件的循环
while true; do
    sleep 600
    # 删除 /var/tmp 和 /tmp 中的文件
    if [ "$(ls -A /var/tmp)" ]; then
        rm -rf /var/tmp/*
    fi

    if [ "$(ls -A /tmp)" ]; then
        rm -rf /tmp/*
    fi
done &