package com.zb.kl.service.impl;

import cn.hutool.core.text.CharSequenceUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.Const;
import com.zb.kl.common.ResponseCode;
import com.zb.kl.common.StatusConst;
import com.zb.kl.enums.LoadStrategyEnum;
import com.zb.kl.kldtcommons.entity.dto.RequestParamDto;
import com.zb.kl.kldtcommons.entity.dto.ResourcesServiceExecuteDto;
import com.zb.kl.kldtcommons.entity.dto.ServiceExecuteDto;
import com.zb.kl.kldtcommons.utils.RedisUtil;
import com.zb.kl.service.GatewayService;
import com.zb.kl.service.LoadService;
import com.zb.kl.service.RoundRobinService;
import com.zb.kl.util.OkHttpCli;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Map;
import java.util.concurrent.TimeoutException;

/**
 * 网关服务
 */
@Slf4j
@Service
public class GatewayServiceImpl implements GatewayService {

    public static final String PROTOCOL = "http://";
    @Resource
    private OkHttpCli okHttpCli;
    @Resource
    private RoundRobinService roundRobinService;
    @Resource
    private RedisUtil redisUtil;
    //接口调用最大次数限制
    private static int maxRetries = 2;

    @Override
    public APIResponse invoke(RequestParamDto requestParamDto) {
        try {
            //轮询获取服务器IP
            LoadService loadService = LoadStrategyEnum.getByType(Const.ROUND_ROBIN);
            //String serverIP = loadService.getServerIP(requestParamDto.getAbilityId(), requestParamDto.getProcessCode(), requestParamDto.getTwinId());
            String serverIP = loadService.getServerIP(requestParamDto);
            String method = requestParamDto.getMethod();
            //方法名前带/时去掉,拼URL时会加上,此处带不带/都兼容下
            method = CharSequenceUtil.removePrefix(method, "/");
            //端口号,可能有,可能无
            String port = requestParamDto.getPort();
            //拼接后的完整接口URL地址
            String url;
            if (CharSequenceUtil.isNotEmpty(port)) {
                url = PROTOCOL + serverIP + ":" + port + "/" + method;
            } else {
                url = PROTOCOL + serverIP + "/" + method;
            }
            //当前重试次数
            int currentRetry = 0;
            APIResponse apiResponse = new APIResponse();
            while (currentRetry <= maxRetries) {
                //判断是POST还是GET请求
                try {
                    if (Const.REQUEST_TYPE_POST.equalsIgnoreCase(requestParamDto.getRequestType())) {
                        apiResponse = okHttpCli.doPostJson(url, requestParamDto.getParams());
                    } else {
                        //GET请求,如:http://192.168.1.53:8081/demo/digitalTwin/create?flowId=1&twinId=DigitalTwin-2
                        apiResponse = okHttpCli.doGet(url);
                    }
                    // 如果请求成功，则跳出循环
                    break;
                } catch (TimeoutException e) {
                    currentRetry++; // 增加重试次数
                    log.error("调用外部接口超时（尝试次数：{}）,url={},入参={},e={}", currentRetry, url, JSON.toJSON(requestParamDto), e);
                    return APIResponse.failure(StatusConst.GATEWAY_TIMEOUT_CODE, "调用外部接口超时（尝试次数=" + currentRetry + "）,url=" + url + ",入参=" + JSON.toJSON(apiResponse) + ",原因=" + e);
                } catch (Exception e) {
                    log.error("调用外部接口异常,url={},入参={},e={}", url, JSON.toJSON(requestParamDto), e);
                    return APIResponse.failure(StatusConst.GATEWAY_FAIL_CODE, "调用外部接口异常,url=" + url + ",入参=" + JSON.toJSON(apiResponse) + ",原因=" + e);
                }
            }

            //请求不成功时
            if (!ResponseCode.SUCCESS.getCode().equals(apiResponse.getCode())) {
                log.error("调用外部接口失败,url={},入参={},结果={}", url, JSON.toJSON(requestParamDto), JSON.toJSON(apiResponse));
                return APIResponse.failure(1, "接口外部调用异常,url=" + url + ",入参=" + JSON.toJSON(requestParamDto) + ",结果=" + JSON.toJSON(apiResponse));
            }
            //成功时
            log.info("调用外部接口成功,url={},入参={},结果={}", url, JSON.toJSON(requestParamDto), JSON.toJSON(apiResponse));
            return apiResponse;

        } catch (Exception e) {
            log.error("invoke->接口调用异常,e={}", e);
            return APIResponse.failure(1, "接口调用异常", e);
        }
    }

    /**
     * 调用孪生体执行服务方法
     *
     * @param serviceExecuteDto
     * @return
     */
    @Override
    public APIResponse executeTwinBody(ServiceExecuteDto serviceExecuteDto) {
        String resultStr = null;
        try {
            Long abilityCode = serviceExecuteDto.getAbilityCode();
            String twinCode = serviceExecuteDto.getTwinCode();
            String serviceCode = serviceExecuteDto.getServiceCode();
            //引擎执行参数
            Map<String, Object> engineParams = serviceExecuteDto.getEngineParams();
            engineParams.put("abilityCode", abilityCode);
            engineParams.put("twinCode", twinCode);
            engineParams.put("serviceCode", serviceCode);
            engineParams.put("entityCode", serviceExecuteDto.getEntityCode());

            //轮询获取服务器IP
            LoadService loadService = LoadStrategyEnum.getByType(Const.ROUND_ROBIN);
            //通过能力中心id和孪生体名字查询服务IP
            String serverIP = loadService.getServerIPByAbilityCodeAndTwinCode(abilityCode, twinCode);
            if (CharSequenceUtil.isEmpty(serverIP)) {
                //todo 临时方案,配合宗源展示孪生体未上线信息
                Map<String, Object> map = Maps.newHashMap();
                map.put("twinStatus", false);
                return APIResponse.success(0, "该孪生体未上线", map);
//                return APIResponse.failure(-1, "该孪生体未上线");
            }

            String method = "kunlun/dt/api/entity/" + twinCode + "/Services/" + serviceCode;
            //方法名前带/时去掉,拼URL时会加上,此处带不带/都兼容下
            method = CharSequenceUtil.removePrefix(method, "/");
            //端口号,可能有,可能无
            String port = "7667";
            //拼接后的完整接口URL地址
            String url;
            if (CharSequenceUtil.isNotEmpty(port)) {
                url = PROTOCOL + serverIP + ":" + port + "/" + method;
            } else {
                url = PROTOCOL + serverIP + "/" + method;
            }
            //当前重试次数
            int currentRetry = 0;
            APIResponse apiResponse = new APIResponse();
            while (currentRetry <= maxRetries) {
                //判断是POST还是GET请求
                try {
                    apiResponse = okHttpCli.doPostJson(url, JSON.toJSONString(serviceExecuteDto.getEngineParams()));
                    // 如果请求成功，则跳出循环
                    break;
                } catch (TimeoutException e) {
                    currentRetry++; // 增加重试次数
                    log.error("调用外部接口超时（尝试次数：{}）,url={},入参={},e={}", currentRetry, url, JSON.toJSON(engineParams), e);
                    return APIResponse.failure(2, "调用外部接口超时（尝试次数=" + currentRetry + "）,url=" + url + ",入参=" + JSON.toJSON(apiResponse) + ",原因=" + e);
                    //TODO 超时后切换服务器，先查zk存活的服务器,再重新初始化
                } catch (Exception e) {
                    log.error("调用外部接口异常,url={},入参={},e={}", url, JSON.toJSON(engineParams), e);
                    return APIResponse.failure(1, "调用外部接口异常,url=" + url + ",入参=" + JSON.toJSON(apiResponse) + ",原因=" + e);
                }
            }

            //请求不成功时
            if (!ResponseCode.SUCCESS.getCode().equals(apiResponse.getCode())) {
                log.error("调用外部接口失败,url={},入参={},结果={}", url, JSON.toJSON(engineParams), JSON.toJSON(apiResponse));
                return APIResponse.failure(1, "接口外部调用异常,url=" + url + ",入参=" + JSON.toJSON(engineParams) + ",结果=" + JSON.toJSON(apiResponse));
            }
            log.info("调用外部接口成功,url={},入参={},结果={}", url, JSON.toJSON(engineParams), JSON.toJSON(apiResponse));
            try {
                if (apiResponse.getData() != null) {
                    JSONObject twinResultJsonObj = JSON.parseObject((String) apiResponse.getData());
                    /**
                     * twinResultJsonObj有2种结构：
                     * 1.dataset结构,data是数组,{\"code\":100000,\"data\":{\"schema\":[{\"dataType\":\"STRING\",\"name\":\"showName\",\"description\":\"AspectModel show name\",\"order\":0},{\"dataType\":\"DOUBLE\",\"name\":\"latitude\",\"description\":\"latitude\",\"order\":0},{\"dataType\":\"STRING\",\"name\":\"name\",\"description\":\"AspectModel name\",\"order\":0},{\"dataType\":\"STRING\",\"name\":\"description\",\"description\":\"AspectModel description\",\"order\":0},{\"dataType\":\"STRING\",\"name\":\"flightId\",\"description\":\"flightId\",\"order\":0},{\"dataType\":\"DOUBLE\",\"name\":\"height\",\"description\":\"height\",\"order\":0},{\"dataType\":\"DOUBLE\",\"name\":\"longitude\",\"description\":\"longitude\",\"order\":0}],\"data\":[{\"latitude\":117.6,\"flightId\":\"202405101650\",\"height\":10000.0,\"longitude\":40.07}]},\"message\":\"请求成功\"}
                     * 2.JsonObject结构，无嵌套，{"latitude":117.6,"flightId":"202405101650","height":10000.0,"longitude":40.07}
                     */
                    //判断执行引擎执行结果状态是否成功
                    if (twinResultJsonObj.containsKey("code") && twinResultJsonObj.get("code").equals(StatusConst.ENGINE_SUCCESS_CODE)) {
                        JSONObject twinResultDataObj = twinResultJsonObj.getJSONObject("data");
                        return APIResponse.success(twinResultDataObj);
                    }
                }
            } catch (Exception e) {
                log.error("解析孪生体出参异常,e{}", e);
            }

            return apiResponse;

        } catch (Exception e) {
            return APIResponse.failure(-1, "执行失败,原因为：" + resultStr);
        }
    }

    /**
     * 调用资源服务执行方法
     *
     * @param resourcesServiceExecuteDto
     * @return
     */
    @Override
    public APIResponse executeResources(ResourcesServiceExecuteDto resourcesServiceExecuteDto) {
        try {
            //轮询获取服务器IP
            LoadService loadService = LoadStrategyEnum.getByType(Const.RESOURCES_SERVICE_ROUND_ROBIN);
            String serverIP = loadService.getResourceServiceServerIP();
            //资源名称
            String resourceName = resourcesServiceExecuteDto.getResourceCode();
            //服务名称
            String serviceName = resourcesServiceExecuteDto.getServiceCode();
            String url = PROTOCOL + serverIP + ":7667/kunlun/dt/api/resource/" + resourceName + "/Services/" + serviceName;
            //调用方法入参
            String engineParams = JSON.toJSONString(resourcesServiceExecuteDto.getEngineParams());
            //当前重试次数
            int currentRetry = 0;
            APIResponse apiResponse = new APIResponse();
            while (currentRetry <= maxRetries) {
                try {
                    apiResponse = okHttpCli.doPostJson(url, engineParams);
                    // 如果请求成功，则跳出循环
                    break;
                } catch (TimeoutException e) {
                    currentRetry++; // 增加重试次数
                    log.error("调用资源服务接口超时（尝试次数：{}）,url={},入参={},e={}", currentRetry, url, JSON.toJSON(resourcesServiceExecuteDto), e);
                    return APIResponse.failure(2, "调用资源服务接口超时（尝试次数=" + currentRetry + "）,url=" + url + ",入参=" + JSON.toJSON(apiResponse) + ",原因=" + e);

                } catch (Exception e) {
                    log.error("调用资源服务接口异常,url={},入参={},e={}", url, JSON.toJSON(resourcesServiceExecuteDto), e);
                    return APIResponse.failure(1, "调用资源服务接口异常,url=" + url + ",入参=" + JSON.toJSON(apiResponse) + ",原因=" + e);
                }
            }

            //网关调用失败时，网关还没调到其它服务自己失败的情况
            if (!ResponseCode.SUCCESS.getCode().equals(apiResponse.getCode())) {
                log.error("网关调用失败,url={},入参={},结果={}", url, JSON.toJSON(resourcesServiceExecuteDto), JSON.toJSON(apiResponse));
                String msg = apiResponse.getMsg();
                return APIResponse.failure(1, "网关调用失败,url=" + url + ",入参=" + JSON.toJSON(resourcesServiceExecuteDto) + ",结果=" + msg);
            }
            log.info("调用资源服务接口成功,url={},入参={},结果={}", url, JSON.toJSON(engineParams), JSON.toJSON(apiResponse));
            try {
                if (apiResponse.getData() != null) {
                    JSONObject twinResultJsonObj = JSON.parseObject((String) apiResponse.getData());
                    /**
                     * twinResultJsonObj有2种结构：
                     * 1.dataset结构,data是数组,{\"code\":100000,\"data\":{\"schema\":[{\"dataType\":\"STRING\",\"name\":\"showName\",\"description\":\"AspectModel show name\",\"order\":0},{\"dataType\":\"DOUBLE\",\"name\":\"latitude\",\"description\":\"latitude\",\"order\":0},{\"dataType\":\"STRING\",\"name\":\"name\",\"description\":\"AspectModel name\",\"order\":0},{\"dataType\":\"STRING\",\"name\":\"description\",\"description\":\"AspectModel description\",\"order\":0},{\"dataType\":\"STRING\",\"name\":\"flightId\",\"description\":\"flightId\",\"order\":0},{\"dataType\":\"DOUBLE\",\"name\":\"height\",\"description\":\"height\",\"order\":0},{\"dataType\":\"DOUBLE\",\"name\":\"longitude\",\"description\":\"longitude\",\"order\":0}],\"data\":[{\"latitude\":117.6,\"flightId\":\"202405101650\",\"height\":10000.0,\"longitude\":40.07}]},\"message\":\"请求成功\"}
                     * 2.JsonObject结构，无嵌套，{"latitude":117.6,"flightId":"202405101650","height":10000.0,"longitude":40.07}
                     */
                    //判断执行引擎执行结果状态是否成功
                    if (twinResultJsonObj.containsKey("code") && twinResultJsonObj.get("code").equals(StatusConst.ENGINE_SUCCESS_CODE)) {
                        JSONObject twinResultDataObj = twinResultJsonObj.getJSONObject("data");
                        return APIResponse.success(twinResultDataObj);
                    } else {
                        String message = twinResultJsonObj.getString("message");
                        return APIResponse.failure(-1, message);
                    }
                }
            } catch (Exception e) {
                log.error("解析资源服务出参异常,e={}", e);
            }
            return apiResponse;
        } catch (Exception e) {
            log.error("invoke->调用资源服务接口异常,e={}", e);
            return APIResponse.failure(1, "调用资源服务接口异常", e);
        }
    }

}
