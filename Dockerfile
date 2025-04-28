FROM swr.cn-southwest-2.myhuaweicloud.com/openlibing/openeuler-base:latest
ENV PROJECT_NAME_PATH openlibing-platform-release
# PROJECT_HOME 构建成镜像之后，存放的目录位置
ENV PROJECT_HOME /opt/app/openlibing
ENV USER_NAME openlibing
ENV GROUP_NAME openlibing
# 设置编码
ENV LANG C.UTF-8
# 设置时区
ENV TZ=Asia/Shanghai

# 设置 umask 077，这会导致新创建的目录权限默认为 700，新创建的文件权限默认为 600
RUN umask 077 && mkdir -p  $PROJECT_HOME && \
    # 使用 sed 命令修改 Yum 源文件
    sed -i 's/^metalink/#metalink/' /etc/yum.repos.d/openEuler.repo && \
    sed -i 's/^#baseurl/baseurl/' /etc/yum.repos.d/openEuler.repo && \
    sed -i 's#repo.openeuler.org#repo.huaweicloud.com/openeuler#' /etc/yum.repos.d/openEuler.repo && \
    # 容器安全整改
    sed -i "/^umask/d" /etc/bashrc && \
    echo "umask 0077" >> /etc/bashrc && \
    echo "umask 0077" >> /root/.bashrc && \
    echo "set +o history" >> /etc/bashrc && \
    echo "set +o history" >> /root/.bashrc && \
    source /etc/bashrc && \
    source /root/.bashrc && \
    # 安装依赖
    yum install -y git shadow passwd

#复制启动脚本和ja
COPY ./start.sh $PROJECT_HOME/start.sh
COPY ./entrypoint.sh $PROJECT_HOME/entrypoint.sh
COPY ./monitor.sh $PROJECT_HOME/monitor.sh
COPY ./tcpFile.ks $PROJECT_HOME/keys/tcpFile.ks
COPY ./tcsFile.ks $PROJECT_HOME/keys/tcsFile.ks
COPY ./tcwFile.ks $PROJECT_HOME/keys/tcwFile.ks
COPY ./redis.crt $PROJECT_HOME/keys/redis.crt
COPY ./mysql.crt $PROJECT_HOME/keys/mysql.crt
COPY ./target/${PROJECT_NAME_PATH}-1.0-SNAPSHOT.jar $PROJECT_HOME/${PROJECT_NAME_PATH}-1.0-SNAPSHOT.jar

#设置rasp
WORKDIR $PROJECT_HOME
RUN git clone https://gitee.com/fengchen-boot/plugins.git
RUN tar -xzvf ./plugins/armorrasp/rasp-24.tgz -C ./
# ssl报错，删除certficate
RUN rm -rf ./rasp/config/certificate
RUN rm -rf ./plugins

# 新增容器用户
RUN adduser $USER_NAME

# 禁止 openlibing 用户和一些系统用户 (sync, shutdown, halt) 登录系统
RUN passwd -l openlibing \
    && usermod -s /sbin/nologin sync \
    && usermod -s /sbin/nologin shutdown \
    && usermod -s /sbin/nologin halt \
    && usermod -s /sbin/nologin openlibing \
    && echo "export TMOUT=1800 readonly TMOUT" >> /etc/profile

# 删除容器镜像自带的JDK
RUN find / -path /sys -prune -o \( -iname "*jdk*" -o -iname "*JDK*" \) -exec rm -rf {} +

# 安装jre
RUN dnf install -y wget && \
        FILENAME=$(wget -qO- https://mirrors.tuna.tsinghua.edu.cn/Adoptium/8/jre/x64/linux/ | grep -oP 'href="\KOpenJDK8U-jre_x64_linux_hotspot_8u\d+b\d+\.tar\.gz(?=")' | sort -V | tail -1) && \
        wget https://mirrors.tuna.tsinghua.edu.cn/Adoptium/8/jre/x64/linux/"${FILENAME}" && \
        # 提取压缩包内顶层目录名
        DIR_NAME=$(tar -tzf "${FILENAME}" | head -1 | cut -d'/' -f1) && \
        # 解压并重命名目录至固定路径
        tar -zxvf "${FILENAME}" && \
        mkdir jre && \
        mv "${DIR_NAME}"/* jre && \
        rm "${FILENAME}" && \
        rm -rf "${DIR_NAME}"
#删除非必要的安装包
RUN rm -rf /usr/bin/gdb* \
    && rm -rf /usr/share/gdb \
    && rm -rf /usr/share/gcc-10.3.1 \
    && rm -rf /usr/bin/lua \
    && rm -rf /usr/lib64/lua \
    && rm -rf /usr/bin/perl \
    && rm -rf /usr/share/lua \
    && rm -rf /tmp/* \
    && rm -rf /usr/bin/ar \
    && rm -rf /usr/bin/gcc \
    && rm -rf /usr/bin/ld \
    && rm -rf /usr/bin/objdump \
    && rm -rf /usr/lib/gcc \
    && rm -rf /usr/libexec/gcc \
    && rm -rf /usr/share/doc/binutils \
    && rm -rf /usr/share/doc/gcc \
    && rm -rf /usr/share/licenses/binutils \
    && rm -rf /usr/share/licenses/gcc \
    && rm -rf /usr/share/licenses/glibc \
    && rm -rf /usr/share/locale/ar \
    && rm -rf /var/lib/alternatives/ld \
    && yum remove gdb-gdbserver java-1.8.0-openjdk openldap-servers openldap-clients -y \
    && yum clean all

# 安全配置设置
RUN sed -i "s|HISTSIZE=1000|HISTSIZE=0|" /etc/profile \
    && sed -i "s|PASS_MAX_DAYS[ \t]*99999|PASS_MAX_DAYS 90|" /etc/login.defs \
    && sed -i "s|^PASS_MIN_DAYS[ \t]*.*|PASS_MIN_DAYS 7|" /etc/login.defs \
    && sed -i "s|^PASS_WARN_AGE[ \t]*.*|PASS_WARN_AGE 7|" /etc/login.defs \
    && echo "ALWAYS_SET_PATH=yes" >> /etc/login.defs \
    && echo "retry = 3" >> /etc/security/pwquality.conf \
    && echo "enforce_for_root" >> /etc/security/pwquality.conf \
    && sed -i '/^password/a password required pam_pwhistory.so use_authtok remember=5 enforce_for_root' /etc/pam.d/system-auth \
    && sed -i '/^password/a password required pam_pwhistory.so use_authtok remember=5 enforce_for_root' /etc/pam.d/password-auth \
    && echo "PermitUserEnvironment no" >> /etc/ssh/sshd_config \
    && echo "PasswordAuthentication no" >> /etc/ssh/sshd_config \
    && echo "PermitEmptyPasswords no" >> /etc/ssh/sshd_config \
    && echo "X11Forwarding no" >> /etc/ssh/sshd_config \
    && echo "AllowTcpForwarding no" >> /etc/ssh/sshd_config \
    && sed -i "/^PermitRootLogin/d" /etc/ssh/sshd_config \
    && echo "PermitRootLogin no" >> /etc/ssh/sshd_config \
    && echo "PubkeyAuthentication yes" >> /etc/ssh/sshd_config \
    && echo "ChallengeResponseAuthentication yes" >> /etc/ssh/sshd_config    \
    && echo "IgnoreRhosts yes" >> /etc/ssh/sshd_config    \
    && echo "HostbasedAuthentication no" >> /etc/ssh/sshd_config \
    && echo "ClientAliveInterval 300" | tee -a /etc/ssh/sshd_config \
    && echo "ClientAliveCountMax 3" |  tee -a /etc/ssh/sshd_config \
    && sed -i "/^kernel.sysrq/d" /etc/sysctl.conf \
    && echo "kernel.sysrq=1" >> /etc/sysctl.conf \
    && sed -i "/^kernel.dmesg_restrict/d" /etc/sysctl.conf \
    && echo "kernel.dmesg_restrict=1" >> /etc/sysctl.conf \
    && sed -i "/^net.ipv4.conf.all.accept_redirects/d" /etc/sysctl.conf \
    && sed -i "/^net.ipv6.conf.all.accept_redirects/d" /etc/sysctl.conf \
    && sed -i "/^net.ipv4.conf.all.secure_redirects/d" /etc/sysctl.conf \
    && sed -i "/^net.ipv6.conf.all.secure_redirects/d" /etc/sysctl.conf \
    && sed -i "/^net.ipv4.conf.default.secure_redirects/d" /etc/sysctl.conf \
    && echo "net.ipv4.conf.all.accept_redirects=0" >> /etc/sysctl.conf \
    && echo "net.ipv6.conf.all.accept_redirects=0" | tee -a /etc/sysctl.conf \
    && echo "net.ipv4.conf.all.secure_redirects=0" >> /etc/sysctl.conf  \
    && echo "net.ipv6.conf.all.secure_redirects=0" >> /etc/sysctl.conf \
    && echo "net.ipv4.conf.default.secure_redirects=0" >> /etc/sysctl.conf \
    && echo "net.ipv4.ip_forward=0" | tee -a /etc/sysctl.conf  \
    && echo "net.ipv6.conf.all.forwarding=0" >> /etc/sysctl.conf \
    && sed -i "/^net.ipv4.conf.all.send_redirects/d" /etc/sysctl.conf \
    && sed -i "/^net.ipv4.conf.default.send_redirects/d" /etc/sysctl.conf \
    && echo "net.ipv4.conf.all.send_redirects=0" >> /etc/sysctl.conf \
    && echo "net.ipv4.conf.default.send_redirects=0" | tee -a /etc/sysctl.conf \
    && sed -i "/^net.ipv4.icmp_ignore_bogus_error_reponses/d" /etc/sysctl.conf \
    && echo "net.ipv4.icmp_ignore_bogus_error_reponses=1" >> /etc/sysctl.conf \
    && sed -i "/^net.ipv4.conf.all.accept_source_route/d" /etc/sysctl.conf \
    && echo "net.ipv4.conf.all.accept_source_route=0" >> /etc/sysctl.conf \
    && sed -i "/^net.ipv4.conf.default.accept_source_route=0/d" /etc/sysctl.conf \
    && echo "net.ipv4.conf.default.accept_source_route=0" >> /etc/sysctl.conf \
    && sed -i "/^net.ipv4.conf.all.rp_filter=0/d" /etc/sysctl.conf \
    && echo "net.ipv4.conf.all.rp_filter=1" >> /etc/sysctl.conf \
    && sed -i "/^net.ipv4.conf.default.rp_filter=0/d" /etc/sysctl.conf \
    && echo "net.ipv4.conf.default.rp_filter=1" >> /etc/sysctl.conf \
    && sed -i "/^net.ipv6.conf.all.accept_source_route/d" /etc/sysctl.conf \
    && echo "net.ipv6.conf.all.accept_source_route=0" >> /etc/sysctl.conf \
    && sed -i "/net.ipv6.conf.default.accept_source_route/d" /etc/sysctl.conf \
    && echo "net.ipv6.conf.default.all.accept_source_route=0" >> /etc/sysctl.conf \
    && sed -i "/^net.ipv4.tcp_syncookies/d" /etc/sysctl.conf \
    && echo "net.ipv4.tcp_syncookies=1" >> /etc/sysctl.conf \
    && sed -i "/net.ipv6.conf.default.accept_source_route/d" /etc/sysctl.conf \
    && echo "net.ipv6.conf.default.all.accept_source_route=0" >> /etc/sysctl.conf \
    && sed -i '/^auth/a auth required pam_wheel.so use_uid' /etc/pam.d/su \
    && sed -i "/^RSAAuthentication/d" /etc/ssh/sshd_config \
    && sed -i "/^RhostRSAAuthentication /d" /etc/ssh/sshd_config \
    && sed -i "s|unlock_time=60|unlock_time=300|g" /etc/pam.d/system-auth \
    && echo '* soft nofile 2000' |  tee -a /etc/security/limits.conf \
    && echo '* hard nofile 30000' |  tee -a /etc/security/limits.conf \
    && sed -i "s|TMOUT=1800|TMOUT=300|g" /etc/profile \
    && sed -i '/^.*core.*$/d' /etc/security/limits.conf && echo '* hard core 0' | tee -a /etc/security/limits.conf
# 删除非必要安装包
RUN find / -path /sys -prune -o \( -iname "*tcpdump*" \
    -o -iname "*sniffer*" -o -iname "*wireshark*" \
    -o -iname "*Netcat*" -o -iname "*strace*" \
    -o -iname "*readelf*" -o -iname "*cpp*" \
    -o -iname "*dexdump*" \
    -o -iname "*gdb*" \
    -o -iname "*mirror*" \
    -o -iname "ja" \
    -o -iname "*perl*" \
    -o -iname "openldap" \
    -o -iname "trace.py" \
    -o -iname "tracemalloc.py" \
    -o -iname "timeit.py" \
    -o -iname "bdb.py" \
    -o -iname "*pdb.py" \) \
    -exec rm -rf {} +

RUN rm -f /usr/share/man/man1/rview.1.gz /usr/share/man/man1/ex.1.gz /usr/share/man/man1/view.1.gz
# 删除链接符号/opt/app/openlibing/jre/
RUN rm -f /opt/app/openlibing/jre/man/ja

# 脚本文件权限设置
RUN find /var/log -type f -exec chmod 440 {} + \
    && find / -perm /277 -type f \( -name "*.crt" -o -name "*.pem" -o -name "*.key" -o -name "*.sh" -o -name "*.py" -o -name "*.bash" \
            -o -name "*.zsh" -o -name "*.rb" -o -name "*.pl" -o -name "*.ksh" -o -name "*.csh" -o -name "*.js" -o -name "*.lua" -o -name "*.php" \) \
            -exec chmod 444 {} + -exec ls -l {} + \
    && chmod 600 /etc/crontab \
    && chmod 600 /var/log \
    && chmod 600 /usr/lib/rpm/rpm.log

RUN mkdir -p /opt/app/openlibing/rasp/runtime

# 设置容器用户
RUN chown -R $USER_NAME:$GROUP_NAME /opt
USER $USER_NAME

#启动项目
ENTRYPOINT ["/bin/bash","/opt/app/openlibing/entrypoint.sh","start"]
