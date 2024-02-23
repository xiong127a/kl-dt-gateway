package com.zb.kl.service.impl;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.Const;
import com.zb.kl.common.ResponseCode;
import com.zb.kl.model.entity.dto.RequestParamDto;
import com.zb.kl.service.GatewayService;
import com.zb.kl.service.RoundRobinService;
import com.zb.kl.util.OkHttpCli;
import com.zb.kl.util.RedisUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * 网关服务
 */
@Slf4j
@Service
public class GatewayServiceImpl implements GatewayService {

    @Resource
    private OkHttpCli okHttpCli;
    @Resource
    private RoundRobinService roundRobinService;

    @Override
    public APIResponse invoke(RequestParamDto requestParamDto) {
        try {
            //轮询获取服务器IP
            //String serverIP = roundRobinService.getServerIP(requestParamDto.getFlowId()+requestParamDto.getTwinId());
            String serverIP = roundRobinService.getServerIPV2(requestParamDto.getFlowId(), requestParamDto.getTwinId());
            String method = requestParamDto.getMethod();
            //方法名前带/时去掉,拼URL时会加上,此处带不带/都兼容下
            method = StrUtil.removePrefix(method, "/");
            //端口号,可能有,可能无
            String port = requestParamDto.getPort();
            //拼接后的完整接口URL地址
            String url;
            if (StrUtil.isNotEmpty(port)){
                url = "http://" + serverIP + ":" + port + "/" + method;
            }else{
                url = "http://" + serverIP + "/" + method;
            }
            APIResponse apiResponse = new APIResponse();
            //判断是POST还是GET请求
            try {
                if (Const.REQUEST_TYPE_POST.equalsIgnoreCase(requestParamDto.getRequestType())) {
                    apiResponse = okHttpCli.doPostJson(url, requestParamDto.getParams());
                }else{
                    //GET请求,如:http://192.168.1.53:8081/demo/digitalTwin/create?flowId=1&twinId=DigitalTwin-2
                    apiResponse = okHttpCli.doGet(url);
                }
            } catch (Exception e) {
                log.error("调用外部接口异常,url={},入参={},e={}", url, JSON.toJSON(requestParamDto), e);
                return APIResponse.failure(1, "调用外部接口异常,url="+url+",入参={}"+JSON.toJSON(apiResponse)+",原因="+e);
            }
            //请求不成功时
            if (!ResponseCode.SUCCESS.getCode().equals(apiResponse.getCode())){
                log.error("调用外部接口失败,url={},入参={},结果={}", url, JSON.toJSON(requestParamDto), JSON.toJSON(apiResponse));
                return APIResponse.failure(1, "接口外部调用异常,url="+url+",入参={}"+JSON.toJSON(requestParamDto)+",结果={}"+JSON.toJSON(apiResponse));
            }
            //成功时
            log.info("调用外部接口成功,url={},入参={},结果={}", url, JSON.toJSON(requestParamDto), JSON.toJSON(apiResponse));
            return apiResponse;

        } catch (Exception e) {
            log.error("invoke->接口调用异常,e={}", e);
            return APIResponse.failure(1, "接口调用异常", e);
        }
    }

}
