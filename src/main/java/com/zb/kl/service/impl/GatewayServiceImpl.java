package com.zb.kl.service.impl;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.Const;
import com.zb.kl.common.ResponseCode;
import com.zb.kl.enums.LoadStrategyEnum;
import com.zb.kl.kldtcommons.entity.dto.RequestParamDto;
import com.zb.kl.kldtcommons.entity.dto.ServiceExecuteDto;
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

    @Resource
    private OkHttpCli okHttpCli;
    @Resource
    private RoundRobinService roundRobinService;
    //接口调用最大次数限制
    private static int maxRetries = 2;

    @Override
    public APIResponse invoke(RequestParamDto requestParamDto) {
        try {
            //轮询获取服务器IP
            LoadService loadService = LoadStrategyEnum.getByType(Const.ROUND_ROBIN);
            String serverIP = loadService.getServerIP(requestParamDto.getAbilityId(), requestParamDto.getProcessCode(), requestParamDto.getTwinId());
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
            //当前重试次数
            int currentRetry = 0;
            APIResponse apiResponse = new APIResponse();
            while (currentRetry <= maxRetries) {
                //判断是POST还是GET请求
                try {
                    if (Const.REQUEST_TYPE_POST.equalsIgnoreCase(requestParamDto.getRequestType())) {
                        apiResponse = okHttpCli.doPostJson(url, requestParamDto.getParams());
                    }else{
                        //GET请求,如:http://192.168.1.53:8081/demo/digitalTwin/create?flowId=1&twinId=DigitalTwin-2
                        apiResponse = okHttpCli.doGet(url);
                    }
                    // 如果请求成功，则跳出循环
                    break;
                } catch (TimeoutException e) {
                    currentRetry++; // 增加重试次数
                    log.error("调用外部接口超时（尝试次数：{}）,url={},入参={},e={}", currentRetry, url, JSON.toJSON(requestParamDto), e);
                    return APIResponse.failure(2, "调用外部接口超时（尝试次数="+currentRetry+"）,url="+url+",入参="+JSON.toJSON(apiResponse)+",原因="+e);
                    //TODO 超时后切换服务器，先查zk存活的服务器,再重新初始化
                }catch (Exception e) {
                    log.error("调用外部接口异常,url={},入参={},e={}", url, JSON.toJSON(requestParamDto), e);
                    return APIResponse.failure(1, "调用外部接口异常,url="+url+",入参="+JSON.toJSON(apiResponse)+",原因="+e);
                }
            }

            //请求不成功时
            if (!ResponseCode.SUCCESS.getCode().equals(apiResponse.getCode())){
                log.error("调用外部接口失败,url={},入参={},结果={}", url, JSON.toJSON(requestParamDto), JSON.toJSON(apiResponse));
                return APIResponse.failure(1, "接口外部调用异常,url="+url+",入参="+JSON.toJSON(requestParamDto)+",结果="+JSON.toJSON(apiResponse));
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
            Long abilityId = serviceExecuteDto.getAbilityId();
            String twinName = serviceExecuteDto.getTwinName();
            String serviceName = serviceExecuteDto.getServiceName();
            //引擎执行参数
            Map<String, Object> engineParams = serviceExecuteDto.getEngineParams();
            engineParams.put("abilityId", abilityId);
            engineParams.put("twinName", twinName);
            engineParams.put("serviceName", serviceName);
            engineParams.put("entityId", serviceExecuteDto.getEntityId());

            //轮询获取服务器IP
            LoadService loadService = LoadStrategyEnum.getByType(Const.ROUND_ROBIN);
            //通过能力中心id和孪生体名字查询服务IP
            String serverIP = loadService.getServerIPByAbilityIdAndTwinName(abilityId, twinName);
            if (StrUtil.isEmpty(serverIP)){
                return APIResponse.failure(-1, "该孪生体未上线");
            }

            String method = "kunlun/dt/api/entity/"+twinName+"/Services/" + serviceName;
            //方法名前带/时去掉,拼URL时会加上,此处带不带/都兼容下
            method = StrUtil.removePrefix(method, "/");
            //端口号,可能有,可能无
            String port = "7667";
            //拼接后的完整接口URL地址
            String url;
            if (StrUtil.isNotEmpty(port)){
                url = "http://" + serverIP + ":" + port + "/" + method;
            }else{
                url = "http://" + serverIP + "/" + method;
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
                    return APIResponse.failure(2, "调用外部接口超时（尝试次数="+currentRetry+"）,url="+url+",入参="+JSON.toJSON(apiResponse)+",原因="+e);
                    //TODO 超时后切换服务器，先查zk存活的服务器,再重新初始化
                }catch (Exception e) {
                    log.error("调用外部接口异常,url={},入参={},e={}", url, JSON.toJSON(engineParams), e);
                    return APIResponse.failure(1, "调用外部接口异常,url="+url+",入参="+JSON.toJSON(apiResponse)+",原因="+e);
                }
            }

            //请求不成功时
            if (!ResponseCode.SUCCESS.getCode().equals(apiResponse.getCode())){
                log.error("调用外部接口失败,url={},入参={},结果={}", url, JSON.toJSON(engineParams), JSON.toJSON(apiResponse));
                return APIResponse.failure(1, "接口外部调用异常,url="+url+",入参="+JSON.toJSON(engineParams)+",结果="+JSON.toJSON(apiResponse));
            }
            //成功时
            log.info("调用外部接口成功,url={},入参={},结果={}", url, JSON.toJSON(engineParams), JSON.toJSON(apiResponse));
            return apiResponse;

        } catch (Exception e) {
            return APIResponse.failure(-1, "执行失败,原因为：" + resultStr);
        }
    }

}
