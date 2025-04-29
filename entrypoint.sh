#!/bin/bash

# 启动监控脚本，后台运行
bash /opt/app/openlibing/monitor.sh http://127.0.0.1:8085/health-check /opt/app/openlibing/keys &

# 启动启动脚本
bash /opt/app/openlibing/start.sh start



