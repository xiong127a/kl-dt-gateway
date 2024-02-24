#!/bin/bash

pid=`ps -ef |grep java|grep kl-dt-gateway.jar |awk '{print $2}'`
if [ ! $pid  ]; then
    echo "server is not start"
else 
    kill -9  ${pid}
 
fi
 




 
