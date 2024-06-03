#!/bin/bash

pid=`ps -ef |grep java|grep kl-dt-gateway.jar |awk '{print $2}'`
if [ ! $pid  ]; then
    echo "server is not start"
else 
    kill -9  ${pid}
 
fi
rm -rf /opt/apps/kl-dt-gateway/kl-dt-gateway.log
JAVA_MEM_OPTS=" -XX:+PrintClassHistogram -XX:+UseZGC -XX:+UseStringDeduplication -Xms2G -Xmx4G "

#nohup /opt/apps/jdk1.8.0_101/bin/java -jar -Xms2048m -Xmx2048m /opt/apps/kl-dt-gateway/kl-dt-gateway.jar >> /opt/apps/kl-dt-gateway/kl-dt-gateway.log 2>&1 &
#不生成启动日志
nohup /opt/apps/jdk1.8.0_101/bin/java -jar $JAVA_MEM_OPTS /opt/apps/kl-dt-gateway/kl-dt-gateway.jar > /dev/null 2>&1 &
