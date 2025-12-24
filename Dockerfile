FROM openeuler/openeuler:22.03-lts-sp3
ENV PROJECT_NAME openlibing-platform-release
# PROJECT_HOME 构建成镜像之后，存放的目录位置
ENV PROJECT_HOME /opt/app/openlibing
ENV USER_NAME majun
ENV GROUP_NAME majun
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
    #安装依赖
    yum install -y git shadow passwd

# 更新 Yum 包并安装 clamav-update等依赖
RUN yum -y update \
    && yum install -y clamav-update \
    && yum install -y python3 \
    && yum install -y python3-pip \
    && yum install -y git \
    && yum clean all

# 安装twine
RUN pip3 install --no-cache-dir twine

# 配置 clamav
RUN touch /etc/clamd.d/scan.conf \
    && chmod 755 /etc/clamd.d/scan.conf \
    && echo 'LogFile /var/log/clamav/scan.log' >> /etc/clamd.d/scan.conf \
    && echo 'LogFileMaxSize 0' >> /etc/clamd.d/scan.conf \
    && echo 'LogTime yes' >> /etc/clamd.d/scan.conf \
    && echo 'LogSyslog yes' >> /etc/clamd.d/scan.conf \
    && echo 'DatabaseDirectory /var/lib/clamav' >> /etc/clamd.d/scan.conf \
    && echo 'ScanArchive yes' >> /etc/clamd.d/scan.conf \
    && echo 'MaxFileSize 500M' >> /etc/clamd.d/scan.conf \
    && echo 'MaxRecursion 16' >> /etc/clamd.d/scan.conf \
    && echo 'MaxFiles 10000' >> /etc/clamd.d/scan.conf \
    && echo 'MaxEmbeddedPE 10M' >> /etc/clamd.d/scan.conf \
    && echo 'MaxHTMLNormalize 10M' >> /etc/clamd.d/scan.conf \
    && freshclam

#将项目文件添加进容器中
COPY . $PROJECT_HOME/$PROJECT_NAME
#WORKDIR 设置容器工作目录
WORKDIR $PROJECT_HOME/$PROJECT_NAME

#复制启动脚本和ja
COPY ./start.sh $PROJECT_HOME/start.sh
COPY ./entrypoint.sh $PROJECT_HOME/entrypoint.sh
COPY ./monitor.sh $PROJECT_HOME/monitor.sh
COPY ./tcpFile.ks /$PROJECT_NAME/keys/tcpFile.ks
COPY ./tcsFile.ks /$PROJECT_NAME/keys/tcsFile.ks
COPY ./tcwFile.ks /$PROJECT_NAME/keys/tcwFile.ks
COPY ./tcwFile.ks $PROJECT_HOME/tcwFile1.ks
COPY ./tcwFile.ks $PROJECT_HOME/tcwFile2.ks
COPY ./target/${PROJECT_NAME}-1.0-SNAPSHOT.jar $PROJECT_HOME/${PROJECT_NAME}-1.0-SNAPSHOT.jar

#设置rasp
WORKDIR $PROJECT_HOME
RUN  adduser $USER_NAME && \
    # 禁止 majun 用户和一些系统用户 (sync, shutdown, halt) 登录系统
    passwd -l majun && \
    usermod -s /sbin/nologin sync && \
    usermod -s /sbin/nologin shutdown && \
    usermod -s /sbin/nologin halt && \
    usermod -s /sbin/nologin majun && \
    echo "export TMOUT=1800 readonly TMOUT" >> /etc/profile && \
    # 删除容器镜像自带的JDK
    find / -path /sys -prune -o \( -iname "*jdk*" -o -iname "*JDK*" \) -exec rm -rf {} + && \
    # 安装jre
    dnf install -y wget && \
    FILENAME=$(wget -qO- https://mirrors.tuna.tsinghua.edu.cn/Adoptium/21/jre/x64/linux/ | grep -oP 'href="\KOpenJDK21U-jre_x64_linux_hotspot_\d+\.\d+\.\d+_\d+\.tar\.gz(?=")' | sort -V | tail -1) && \
    wget https://mirrors.tuna.tsinghua.edu.cn/Adoptium/21/jre/x64/linux/"${FILENAME}" && \
    # 提取压缩包内顶层目录名
    DIR_NAME=$(tar -tzf "${FILENAME}" | head -1 | cut -d'/' -f1) && \
    # 解压并重命名目录至固定路径
    tar -zxvf "${FILENAME}" && \
    mkdir jre && \
    mv "${DIR_NAME}"/* jre && \
    rm "${FILENAME}" && \
    rm -rf "${DIR_NAME}" && \
    # 删除非必要的调试工具
    rm -rf /usr/bin/gdb* && \
    rm -rf /usr/share/gdb && \
    rm -rf /usr/share/gcc-10.3.1 && \
    rm -rf /usr/bin/lua && \
    rm -rf /usr/lib64/lua && \
    rm -rf /usr/bin/perl && \
    rm -rf /usr/share/lua && \
    rm -rf /tmp/* && \
    rm -rf /usr/bin/ar && \
    rm -rf /usr/bin/gcc && \
    rm -rf /usr/bin/ld && \
    rm -rf /usr/bin/objdump && \
    rm -rf /usr/lib/gcc && \
    rm -rf /usr/libexec/gcc && \
    rm -rf /usr/share/doc/binutils && \
    rm -rf /usr/share/doc/gcc && \
    rm -rf /usr/share/licenses/binutils && \
    rm -rf /usr/share/licenses/gcc && \
    rm -rf /usr/share/licenses/glibc && \
    rm -rf /usr/share/locale/ar && \
    rm -rf /var/lib/alternatives/ld && \
    yum remove gdb-gdbserver java-1.8.0-openjdk openldap-servers openldap-clients -y && \
    yum clean all && \
    # 安全配置设置
    sed -i "s|HISTSIZE=1000|HISTSIZE=0|" /etc/profile && \
    sed -i "s|PASS_MAX_DAYS[ \t]*99999|PASS_MAX_DAYS 90|" /etc/login.defs && \
    sed -i "s|^PASS_MIN_DAYS[ \t]*.*|PASS_MIN_DAYS 7|" /etc/login.defs && \
    sed -i "s|^PASS_WARN_AGE[ \t]*.*|PASS_WARN_AGE 7|" /etc/login.defs && \
    echo "ALWAYS_SET_PATH=yes" >> /etc/login.defs && \
    echo "retry = 3" >> /etc/security/pwquality.conf && \
    echo "enforce_for_root" >> /etc/security/pwquality.conf && \
    sed -i '/^password/a password required pam_pwhistory.so use_authtok remember=5 enforce_for_root' /etc/pam.d/system-auth && \
    sed -i '/^password/a password required pam_pwhistory.so use_authtok remember=5 enforce_for_root' /etc/pam.d/password-auth && \
    echo "PermitUserEnvironment no" >> /etc/ssh/sshd_config && \
    echo "PasswordAuthentication no" >> /etc/ssh/sshd_config && \
    echo "PermitEmptyPasswords no" >> /etc/ssh/sshd_config && \
    echo "X11Forwarding no" >> /etc/ssh/sshd_config && \
    echo "AllowTcpForwarding no" >> /etc/ssh/sshd_config && \
    echo "PermitRootLogin no" >> /etc/ssh/sshd_config && \
    echo "PubkeyAuthentication yes" >> /etc/ssh/sshd_config && \
    echo "PubkeyAuthentication yes" >> /etc/ssh/sshd_config && \
    echo "ChallengeResponseAuthentication yes" >> /etc/ssh/sshd_config && \
    echo "IgnoreRhosts yes" >> /etc/ssh/sshd_config && \
    echo "HostbasedAuthentication no" >> /etc/ssh/sshd_config && \
    echo "ClientAliveInterval 300" | tee -a /etc/ssh/sshd_config && \
    echo "ClientAliveCountMax 3" |  tee -a /etc/ssh/sshd_config && \
    echo "net.ipv4.conf.all.accept_redirects=0" >> /etc/sysctl.conf && \
    echo "net.ipv6.conf.all.accept_redirects=0" | tee -a /etc/sysctl.conf && \
    echo "net.ipv4.conf.all.secure_redirects=0" >> /etc/sysctl.conf && \
    echo "net.ipv6.conf.all.secure_redirects=0" >> /etc/sysctl.conf && \
    echo "net.ipv4.ip_forward=0" | tee -a /etc/sysctl.conf && \
    echo "net.ipv6.conf.all.forwarding=0" >> /etc/sysctl.conf && \
    sed -i '/^auth/a auth required pam_wheel.so use_uid' /etc/pam.d/su && \
    sed -i "/^RSAAuthentication/d" /etc/ssh/sshd_config && \
    sed -i "/^RhostRSAAuthentication /d" /etc/ssh/sshd_config && \
    sed -i "s|unlock_time=60|unlock_time=300|g" /etc/pam.d/system-auth && \
    echo '* soft nofile 2000' |  tee -a /etc/security/limits.conf && \
    echo '* hard nofile 30000' |  tee -a /etc/security/limits.conf && \
    sed -i "s|TMOUT=1800|TMOUT=300|g" /etc/profile && \
    # 删除链接符号
    mkdir -p /opt/app/openlibing/str && \
    mkdir -p /opt/app/openlibing/rasp/runtime && \
    mkdir -p /opt/app/openlibing/scan && \
    mkdir -p /opt/app/openlibing/vss/scan/ && \
    mkdir -p /opt/app/openlibing/lts_vss/rpm_temp/ && \
    mkdir -p /opt/app/openlibing/virus/scan/ && \
    mkdir -p /opt/app/openlibing/verify/scan/ && \
    # 设置容器用户
    chown -R $USER_NAME:$GROUP_NAME /opt && \
    mkdir -p /var/logs/openlibing-platform-release && \
    chown -R $USER_NAME:$GROUP_NAME /var/logs/openlibing-platform-release
RUN mkdir -p $PROJECT_HOME/rasp/runtime
USER $USER_NAME

# 设置工作目录
WORKDIR $PROJECT_HOME

#启动项目
ENTRYPOINT ["/bin/bash","/opt/app/openlibing/entrypoint.sh","start"]

# 设置容器内工作目录
WORKDIR $PROJECT_HOME/rasp/runtime
