package com.zb.kl.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.collect.Maps;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.Const;
import com.zb.kl.common.ResponseCode;
import com.zb.kl.common.StatusConst;
import com.zb.kl.enums.LoadStrategyEnum;
import com.zb.kl.kldtcommons.common.Constant;
import com.zb.kl.kldtcommons.entity.dto.EngineMethodInvokeParamDto;
import com.zb.kl.kldtcommons.entity.dto.RequestParamDto;
import com.zb.kl.model.dto.DataSourceParamDTO;
import com.zb.kl.service.GatewayService;
import com.zb.kl.service.LoadService;
import com.zb.kl.service.TwinServiceRoundRobinService;
import com.zb.kl.util.IgniteCacheUtil;
import com.zb.kl.util.OkHttpCli;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import okio.BufferedSource;
import org.jetbrains.annotations.NotNull;
import org.slf4j.MDC;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.HashMap;
import java.util.Locale;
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
    private ObjectMapper objectMapper;
    @Resource
    private OkHttpCli okHttpCli;
    @Resource
    private TwinServiceRoundRobinService roundRobinService;
    @Resource
    private OkHttpClient okHttpClient;
    //接口调用最大次数限制
    private static int maxRetries = 2;

    /**
     * 孪生体服务调用-区分数字线程，现已经不区分数字线程，不用了
     * @param requestParamDto
     * @return
     */
    /*@Override
    public APIResponse invoke(RequestParamDto requestParamDto) {
        try {
            //轮询获取服务器IP
            LoadService loadService = LoadStrategyEnum.getByType(Const.TWIN_SERVICE_ROUND_ROBIN);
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
    }*/

    /**
     * 通过twinCode初始化孪生体实体
     * @param requestParamDto
     * @return
     */
    @Override
    public APIResponse initTwinServiceByTwinCode(RequestParamDto requestParamDto) {
        try {
            //轮询获取服务器IP
            LoadService loadService = LoadStrategyEnum.getByType(Const.TWIN_SERVICE_BY_TWIN_CODE_ROUND_ROBIN);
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
     * @param abilitycode
     * @param twincode
     * @param entitycode
     * @param servicecode
     * @param params
     * @return
     */
    @Override
    public Object executeTwinBody(String abilitycode, String twincode, String entitycode, String servicecode, Map<String, Object> params) {
        return executeTwinBody(abilitycode, twincode, entitycode, servicecode, params, null, null);
    }

    @Override
    public Object executeTwinBody(String abilitycode, String twincode, String entitycode, String servicecode,
                                  Map<String, Object> params, HttpServletRequest request, HttpServletResponse response) {
        String resultStr = null;
        try {
            MDC.put("abilityCode", abilitycode);
            MDC.put("twinCode", twincode);
            MDC.put("entityCode", entitycode);
            MDC.put("serviceCode", servicecode);

            params.put("abilityCode", abilitycode);
            params.put("entityCode", entitycode);
            //轮询获取服务器IP
            LoadService loadService = LoadStrategyEnum.getByType(Const.TWIN_SERVICE_BY_TWIN_CODE_ROUND_ROBIN);
            //通过能力中心id和孪生体名字查询服务IP
            RequestParamDto requestParamDto = new RequestParamDto();
            requestParamDto.setTwinCode(twincode);
            String serverIP = loadService.getServerIP(requestParamDto);
//            serverIP = "127.0.0.1";
            if (CharSequenceUtil.isEmpty(serverIP)) {
                //todo 临时方案,配合宗源展示孪生体未上线信息
                Map<String, Object> map = Maps.newHashMap();
                map.put("twinStatus", false);
                return APIResponse.success(0, "该孪生体未上线", map);
            }

            String method = "kunlun/dt/api/entity/" + twincode + "/Services/" + servicecode;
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

            // 以流的形式返回
            if (request != null) {
                String acceptHeader = request.getHeader("Accept");
                if (MediaType.APPLICATION_OCTET_STREAM_VALUE.equals(acceptHeader)) {
                    Request httpRequest = createLlmRequest(url, acceptHeader, JSONUtil.toJsonStr(params));
                    if (httpRequest == null) {
                        throw new RuntimeException("httpRequest is null");
                    }
                    try (Response httpRes = okHttpClient.newCall(httpRequest).execute(); var outputStream = response.getOutputStream()) {
                        if (httpRes.isSuccessful()) {
                            response.setContentType(acceptHeader);
                            response.setCharacterEncoding("UTF-8");
                            ResponseBody responseBody = httpRes.body();
                            if (responseBody != null) {
                                BufferedSource source = responseBody.source();
                                while (!source.exhausted()) {
                                    String line = source.readUtf8Line();
                                    if (line != null) {
//                                        System.out.println(line);
                                        outputStream.write(line.getBytes());
                                        outputStream.flush();
                                    }
                                }
                            }
                        } else {
                            throw new RuntimeException("请求失败,状态码为" + httpRes.code() + ",错误信息为" + httpRes.body().string());
                        }
                    } catch (Exception e) {
                        log.error("调用外部接口异常,e={}", e.getMessage());
                    }
                    return null;
                } else if (MediaType.TEXT_EVENT_STREAM_VALUE.equals(acceptHeader)) {
                    Request httpRequest = createLlmRequest(url, acceptHeader, JSONUtil.toJsonStr(params));
                    if (httpRequest == null) {
                        throw new RuntimeException("httpRequest is null");
                    }
                    try {
                        return getFlux(params, url);
                    } catch (Exception e) {
                        log.error("调用外部接口异常,e={}", e.getMessage());
                    }
                }
            }

            //当前重试次数
            int currentRetry = 0;
            APIResponse apiResponse = new APIResponse();
            while (currentRetry <= maxRetries) {
                //判断是POST还是GET请求
                try {
                    apiResponse = okHttpCli.doPostJson(url, JSON.toJSONString(params), request);
                    // 如果请求成功，则跳出循环
                    break;
                } catch (TimeoutException e) {
                    currentRetry++; // 增加重试次数
                    log.error("调用外部接口超时（尝试次数：{}）,url={},入参={},e={}", currentRetry, url, JSON.toJSON(params), e);
                    return APIResponse.failure(2, "调用外部接口超时（尝试次数=" + currentRetry + "）,url=" + url + ",入参=" + JSON.toJSON(apiResponse) + ",原因=" + e);
                } catch (Exception e) {
                    log.error("调用外部接口异常,url={},入参={},e={}", url, JSON.toJSON(params), e);
                    return APIResponse.failure(1, "调用外部接口异常,url=" + url + ",入参=" + JSON.toJSON(apiResponse) + ",原因=" + e);
                }
            }

            //请求不成功时
            if (!ResponseCode.SUCCESS.getCode().equals(apiResponse.getCode())) {
                log.error("调用外部接口失败,url={},入参={},结果={}", url, JSON.toJSON(params), JSON.toJSON(apiResponse));
                return APIResponse.failure(1, "接口外部调用异常,url=" + url + ",入参=" + JSON.toJSON(params) + ",结果=" + JSON.toJSON(apiResponse));
            }
            log.info("调用外部接口成功,url={},入参={},结果={}", url, JSON.toJSON(params), JSON.toJSON(apiResponse));
            try {
                if (apiResponse.getData() != null) {
                    JSONObject twinResultJsonObj = JSON.parseObject((String) apiResponse.getData());
                    String debug = request != null ? request.getHeader("Debug") : null;

                    if (null == debug) {
                        /**
                         * twinResultJsonObj有2种结构：
                         * 1.dataset结构,data是数组,{\"code\":100000,\"data\":{\"schema\":[{\"dataType\":\"STRING\",\"name\":\"showName\",\"description\":\"AspectModel show name\",\"order\":0},{\"dataType\":\"DOUBLE\",\"name\":\"latitude\",\"description\":\"latitude\",\"order\":0},{\"dataType\":\"STRING\",\"name\":\"name\",\"description\":\"AspectModel name\",\"order\":0},{\"dataType\":\"STRING\",\"name\":\"description\",\"description\":\"AspectModel description\",\"order\":0},{\"dataType\":\"STRING\",\"name\":\"flightId\",\"description\":\"flightId\",\"order\":0},{\"dataType\":\"DOUBLE\",\"name\":\"height\",\"description\":\"height\",\"order\":0},{\"dataType\":\"DOUBLE\",\"name\":\"longitude\",\"description\":\"longitude\",\"order\":0}],\"data\":[{\"latitude\":117.6,\"flightId\":\"202405101650\",\"height\":10000.0,\"longitude\":40.07}]},\"message\":\"请求成功\"}
                         * 2.JsonObject结构，无嵌套，{"latitude":117.6,"flightId":"202405101650","height":10000.0,"longitude":40.07}
                         */
                        //判断执行引擎执行结果状态是否成功
                        if (twinResultJsonObj.containsKey("code") && twinResultJsonObj.get("code").equals(StatusConst.ENGINE_SUCCESS_CODE)) {
                            JSONObject data = twinResultJsonObj.getJSONObject("data");
                            //成功时返回{"code":0,"msg":"请求成功！","data":{"schema":[{"code":"result","dataType":"STRING","name":"result","description":"result","ordinal":0}],"data":[{"result":"DigitalTwin"}]}}
                            if ("dataQueryList".equals(servicecode) || "dataDetails".equals(servicecode) || "addDataTable".equals(servicecode) || "dataTableDelete".equals(servicecode)) {
                                return APIResponse.success(analysis(data));
                            }
                            return APIResponse.success(data);
                        } else {
                            Integer code = twinResultJsonObj.getInteger("code");
                            String message = twinResultJsonObj.getString("message");
                            JSONObject data = twinResultJsonObj.getJSONObject("data");
                            //失败时返回：
//                        return APIResponse.failure(code, "引擎执行失败,结果：" + message, data);
                            String errorMsg = "引擎执行失败,结果：" + message;
                            return APIResponse.failure(code, errorMsg, errorMsg);
                        }
                    } else {
                        //判断执行引擎执行结果状态是否成功
                        if (twinResultJsonObj.containsKey("result") && StatusConst.ENGINE_SUCCESS_CODE.equals(twinResultJsonObj.getJSONObject("result").getInteger("code"))) {
                            JSONObject data = twinResultJsonObj.getJSONObject("result").getJSONObject("data");
                            //成功时返回{"code":0,"msg":"请求成功！","data":{"schema":[{"code":"result","dataType":"STRING","name":"result","description":"result","ordinal":0}],"data":[{"result":"DigitalTwin"}]}}
                            if ("dataQueryList".equals(servicecode) || "dataDetails".equals(servicecode) || "addDataTable".equals(servicecode) || "dataTableDelete".equals(servicecode)) {

                                Map<String, Object> map = new HashMap<>();
                                map.put("data", analysis(data));
                                map.put("traceId", twinResultJsonObj.getString("traceId"));
                                return APIResponse.success(map);
                            }

                            Map<String, Object> map = new HashMap<>();
                            map.put("data", data);
                            map.put("traceId", twinResultJsonObj.getString("traceId"));
                            return APIResponse.success(map);

                        } else if (twinResultJsonObj.containsKey("code") && twinResultJsonObj.get("code").equals(StatusConst.ENGINE_SUCCESS_CODE)) {
                            Integer code = twinResultJsonObj.getInteger("code");
                            String message = twinResultJsonObj.getString("message");
                            Object data = twinResultJsonObj.getJSONObject("data");
                            //成功时返回{"code":0,"msg":"请求成功！","data":{"schema":[{"code":"result","dataType":"STRING","name":"result","description":"result","ordinal":0}],"data":[{"result":"DigitalTwin"}]}}
                            if ("dataQueryList".equals(servicecode) || "dataDetails".equals(servicecode) || "addDataTable".equals(servicecode) || "dataTableDelete".equals(servicecode)) {
                                data = analysis((JSONObject) data);
                            }
                            Map<String, Object> map = new HashMap<>();
                            map.put("data", data);
                            map.put("traceId", twinResultJsonObj.getString("traceId"));

                            return APIResponse.success(code, message, map);
                        } else {
                            Integer code = twinResultJsonObj.getInteger("code");
                            String message = twinResultJsonObj.getString("message");
                            JSONObject data = twinResultJsonObj.getJSONObject("data");
                            //失败时返回：
//                        return APIResponse.failure(code, "引擎执行失败,结果：" + message, data);
                            String errorMsg = "引擎执行失败,结果：" + message;

                            Map<String, Object> dataMap = new HashMap<>();
                            dataMap.put("data", errorMsg);
                            Map<String, Object> result = new HashMap<>();

                            result.put("result", dataMap);
                            result.put("traceId", twinResultJsonObj.getString("traceId"));
                            return APIResponse.failure(code, errorMsg, result);
                        }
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

    @NotNull
    private static Flux<String> getFlux(Map<String, Object> params, String url) {
        return WebClient.create()
                .post()
                .uri(url)
                .header(Const.TRACE_ID, MDC.get("traceId") == null ? "" : MDC.get("traceId"))
                .header(HttpHeaders.ACCEPT, MediaType.TEXT_EVENT_STREAM_VALUE)
                .bodyValue(params)
                .retrieve()
                .onStatus(HttpStatus::is4xxClientError, r ->
                        r.bodyToMono(String.class).map(body ->
                                new RuntimeException("Client error: " + body))
                )
                .bodyToFlux(String.class);
    }

    private Request createLlmRequest(String urlString, String accept, String content) {
        try {
            okhttp3.MediaType mediaType = okhttp3.MediaType.parse("application/json");
            RequestBody body = RequestBody.create(content, mediaType);
            return new Request.Builder()
                    .url(urlString)
                    .post(body)
                    .addHeader("Content-Type", "application/json")
                    .addHeader("Accept", accept)
                    .build();
        } catch (Exception e) {
            log.error("createLlmRequest error,e={}", e);
            return null;
        }
    }

    /**
     * 解析孪生体出参
     * @param data
     * @return
     */
    public Object analysis(JSONObject data) {
        Object obj = null;
        JSONArray jsonArray = data.getJSONArray("data");
        if (jsonArray != null && !jsonArray.isEmpty()) {
            String result = jsonArray.getJSONObject(0).getString("result");
            if (result != null && !result.isEmpty() && isValidJson(result)) {
                obj = JSON.parse(result);
            } else {
                obj = result;
            }
        }
        return obj;
    }

    /**
     *  判断字符串是否为json格式
     * @param test
     * @return
     */
    public boolean isValidJson(String test) {
        try {
            objectMapper.readTree(test);
        } catch (Exception e) {
            return false;
        }
        return true;
    }

    /**
     * 调用数字系统服务
     *
     * @param datasourceInstanceId
     * @param serviceCode
     * @param params
     * @return
     */
    @Override
    public APIResponse executeDataSourceService(String datasourceInstanceId, String serviceCode, Map<String, Object> params) {
        try {
            MDC.put("entityCode", datasourceInstanceId);
            MDC.put("serviceCode", serviceCode);

            //轮询获取服务器IP
            LoadService loadService = LoadStrategyEnum.getByType(Const.DATASOURCE_SERVICE_ROUND_ROBIN);
            String serverIP = loadService.getDatasourceServiceServerIP(datasourceInstanceId);
            String url = PROTOCOL + serverIP + ":7667/kunlun/dt/api/datasource/" + datasourceInstanceId + "/Services/" + serviceCode;
            //调用方法入参
            Map requestParams = new HashMap();
            if (CollUtil.isNotEmpty(params)) {
                requestParams.putAll(params);
            }
            String engineParams = JSON.toJSONString(requestParams);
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
                    log.error("调用数据源服务接口超时（尝试次数：{}）,url={},入参={},e={}", currentRetry, url, JSON.toJSON(params), e);
                    return APIResponse.failure(2, "调用数据源服务接口超时（尝试次数=" + currentRetry + "）,url=" + url + ",入参=" + JSON.toJSON(apiResponse) + ",原因=" + e);

                } catch (Exception e) {
                    log.error("调用数据源服务接口异常,url={},入参={},e={}", url, JSON.toJSON(params), e);
                    return APIResponse.failure(1, "调用数据源服务接口异常,url=" + url + ",入参=" + JSON.toJSON(apiResponse) + ",原因=" + e);
                }
            }

            //网关调用失败时，网关还没调到其它服务自己失败的情况
            if (!ResponseCode.SUCCESS.getCode().equals(apiResponse.getCode())) {
                log.error("网关调用失败,url={},入参={},结果={}", url, JSON.toJSON(params), JSON.toJSON(apiResponse));
                String msg = apiResponse.getMsg();
                return APIResponse.failure(1, "网关调用失败,url=" + url + ",入参=" + JSON.toJSON(params) + ",结果=" + msg);
            }
            log.info("调用数据源服务接口成功,url={},入参={},结果={}", url, JSON.toJSON(engineParams), JSON.toJSON(apiResponse));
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
                log.error("解析数据源服务出参异常,e={}", e);
            }
            return apiResponse;
        } catch (Exception e) {
            log.error("invoke->调用数据源服务接口异常,e={}", e);
            return APIResponse.failure(1, "调用数据源服务接口异常", e);
        }
    }

    /**
     * 调用资源服务执行方法
     *
     * @param resourcecode
     * @param servicecode
     * @param params
     * @return
     */
    @Override
    public APIResponse executeResources(String resourcecode, String servicecode, Map<String, Object> params) {
        try {
            MDC.put("entityCode", resourcecode);
            MDC.put("serviceCode", servicecode);

            //轮询获取服务器IP
            LoadService loadService = LoadStrategyEnum.getByType(Const.RESOURCES_SERVICE_ROUND_ROBIN);
            String serverIP = loadService.getResourceServiceServerIP();
            String url = PROTOCOL + serverIP + ":7667/kunlun/dt/api/resource/" + resourcecode + "/Services/" + servicecode;
            //调用方法入参
            String engineParams = JSON.toJSONString(params);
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
                    log.error("调用资源服务接口超时（尝试次数：{}）,url={},入参={},e={}", currentRetry, url, JSON.toJSON(params), e);
                    return APIResponse.failure(2, "调用资源服务接口超时（尝试次数=" + currentRetry + "）,url=" + url + ",入参=" + JSON.toJSON(apiResponse) + ",原因=" + e);

                } catch (Exception e) {
                    log.error("调用资源服务接口异常,url={},入参={},e={}", url, JSON.toJSON(params), e);
                    return APIResponse.failure(1, "调用资源服务接口异常,url=" + url + ",入参=" + JSON.toJSON(apiResponse) + ",原因=" + e);
                }
            }

            //网关调用失败时，网关还没调到其它服务自己失败的情况
            if (!ResponseCode.SUCCESS.getCode().equals(apiResponse.getCode())) {
                log.error("网关调用失败,url={},入参={},结果={}", url, JSON.toJSON(params), JSON.toJSON(apiResponse));
                String msg = apiResponse.getMsg();
                return APIResponse.failure(1, "网关调用失败,url=" + url + ",入参=" + JSON.toJSON(params) + ",结果=" + msg);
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
                        if (Constant.addOrganizationEntity.equals(servicecode) || Constant.updateOrganizationEntity.equals(servicecode)) {
                            if (twinResultDataObj != null && twinResultDataObj.containsKey("data")) {
                                JSONArray dataArray = twinResultDataObj.getJSONArray("data");
                                if (dataArray != null && !dataArray.isEmpty()) {
                                    JSONObject dataObj = dataArray.getJSONObject(0);
                                    if (!dataObj.getBoolean("status")) {
                                        return APIResponse.failure(-1, dataObj.getString("message"));
                                    }
                                }
                            }
                        }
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

    /**
     * engine服务接口调用
     * @param request
     * @return
     */
    @Override
    public APIResponse engineMethodInvoke(EngineMethodInvokeParamDto request) {
        try {
            //轮询获取服务器IP
            LoadService loadService = LoadStrategyEnum.getByType(Const.ENGINE_METHOD_ROUND_ROBIN);
            String serverIP = loadService.getEngineMethodServerIP(request);
            String method = request.getMethod();
            //方法名前带/时去掉,拼URL时会加上,此处带不带/都兼容下
            method = CharSequenceUtil.removePrefix(method, "/");
            //端口号,可能有,可能无
            String port = request.getPort();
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
                    if (Const.REQUEST_TYPE_POST.equalsIgnoreCase(request.getRequestType())) {
                        apiResponse = okHttpCli.doPostJson(url, request.getParams());
                    } else {
                        //GET请求,如:http://192.168.1.53:8081/demo/digitalTwin/create?flowId=1&twinId=DigitalTwin-2
                        apiResponse = okHttpCli.doGet(url);
                    }
                    // 如果请求成功，则跳出循环
                    break;
                } catch (TimeoutException e) {
                    currentRetry++; // 增加重试次数
                    log.error("调用外部接口超时（尝试次数：{}）,url={},入参={},e={}", currentRetry, url, JSON.toJSON(request), e);
                    return APIResponse.failure(StatusConst.GATEWAY_TIMEOUT_CODE, "调用外部接口超时（尝试次数=" + currentRetry + "）,url=" + url + ",入参=" + JSON.toJSON(apiResponse) + ",原因=" + e);
                } catch (Exception e) {
                    log.error("调用外部接口异常,url={},入参={},e={}", url, JSON.toJSON(request), e);
                    return APIResponse.failure(StatusConst.GATEWAY_FAIL_CODE, "调用外部接口异常,url=" + url + ",入参=" + JSON.toJSON(apiResponse) + ",原因=" + e);
                }
            }

            //请求不成功时
            if (!ResponseCode.SUCCESS.getCode().equals(apiResponse.getCode())) {
                log.error("调用外部接口失败,url={},入参={},结果={}", url, JSON.toJSON(request), JSON.toJSON(apiResponse));

                return APIResponse.failure(1, "接口外部调用异常,url=" + url + ",入参=" + JSON.toJSON(request) + ",结果=" + JSON.toJSON(apiResponse));
            }
            //成功时
            log.info("调用外部接口成功,url={},入参={},结果={}", url, JSON.toJSON(request), JSON.toJSON(apiResponse));
            return apiResponse;

        } catch (Exception e) {
            log.error("engineMethodInvoke->接口调用异常,e={}", e);
            return APIResponse.failure(1, "接口调用异常", e);
        }
    }

    /**
     * 初始化数据源服务
     *
     * @param request
     * @return
     */
    @Override
    public APIResponse initDatasourceService(DataSourceParamDTO request) {
        /**
         * 添加缓存
         * key：DIGITAL:SYSTEM:【能力中心code】:【数据源id】
         * value：【数据源参数】,如：{"connectionParams":"{\"other\":{\"aa\":\"aa222\"},\"model\":\"deepseek-r1-distill-qwen\",\"host\":\"192.168.20.67\",\"path\":\"v1/chat/completions\",\"port\":3000,\"secretKey\":\"Bearer sk-f11Yuhk0kymwzVBy15Ba991b77A343B684744c4d775e0d95\",\"temperature\":\"0.6\",\"topP\":\"0.95\",\"maxTokens\":\"8000\"}","dbType":"vllm","id":"89"}
         */
        Map<String, Object> dataSourceParam = new HashMap<>();
        dataSourceParam.put("id", request.getId());
        dataSourceParam.put("dbType", request.getDbType().toUpperCase(Locale.ROOT));
        dataSourceParam.put("connectionParams", request.getConnectionParams());
        IgniteCacheUtil.addObjValue(Const.DIGITAL_SYSTEM + request.getAbilityCode() + ":" + request.getId(), dataSourceParam);
        return APIResponse.success();
    }

    /**
     * 销毁数据源服务
     *
     * @param request
     * @return
     */
    @Override
    public APIResponse destroyDatasourceService(DataSourceParamDTO request) {
        IgniteCacheUtil.delKey(Const.DIGITAL_SYSTEM + request.getAbilityCode() + ":" + request.getId());
        return APIResponse.success();
    }

    @Override
    public Object executeModelService(String abilitycode, String twincode, String entitycode, String propCode, String function, Map<String, Object> params, String accept) {
        String resultStr = null;
        try {
            MDC.put("abilityCode", abilitycode);
            MDC.put("twinCode", twincode);
            MDC.put("entityCode", entitycode);
            MDC.put("serviceCode", function);

            //轮询获取服务器IP
            LoadService loadService = LoadStrategyEnum.getByType(Const.TWIN_SERVICE_BY_TWIN_CODE_ROUND_ROBIN);
            //通过能力中心id和孪生体名字查询服务IP
            RequestParamDto requestParamDto = new RequestParamDto();
            requestParamDto.setTwinCode(twincode);
            String serverIP = loadService.getServerIP(requestParamDto);

            String url = String.format("http://%s:7667/kunlun/%s/twin/%s/entity/%s/prop/%s/function/%s",
                    serverIP, abilitycode, twincode, entitycode, propCode, function);

            if (MediaType.TEXT_EVENT_STREAM_VALUE.equals(accept)) {
                return getFlux(params, url);
            }

            //当前重试次数
            int currentRetry = 0;
            APIResponse apiResponse = new APIResponse();
            while (currentRetry <= maxRetries) {
                //判断是POST还是GET请求
                try {
                    apiResponse = okHttpCli.doPostJson(url, JSON.toJSONString(params));
                    // 如果请求成功，则跳出循环
                    break;
                } catch (TimeoutException e) {
                    currentRetry++; // 增加重试次数
                    log.error("调用外部接口超时（尝试次数：{}）,url={},入参={},e={}", currentRetry, url, JSON.toJSON(params), e);
                    return APIResponse.failure(2, "调用外部接口超时（尝试次数=" + currentRetry + "）,url=" + url + ",入参=" + JSON.toJSON(apiResponse) + ",原因=" + e);
                } catch (Exception e) {
                    log.error("调用外部接口异常,url={},入参={},e={}", url, JSON.toJSON(params), e);
                    return APIResponse.failure(1, "调用外部接口异常,url=" + url + ",入参=" + JSON.toJSON(apiResponse) + ",原因=" + e);
                }
            }

            //请求不成功时
            if (!ResponseCode.SUCCESS.getCode().equals(apiResponse.getCode())) {
                log.error("调用外部接口失败,url={},入参={},结果={}", url, JSON.toJSON(params), JSON.toJSON(apiResponse));
                return APIResponse.failure(1, "接口外部调用异常,url=" + url + ",入参=" + JSON.toJSON(params) + ",结果=" + JSON.toJSON(apiResponse));
            }
            log.info("调用外部接口成功,url={},入参={},结果={}", url, JSON.toJSON(params), JSON.toJSON(apiResponse));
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
                        JSONObject data = twinResultJsonObj.getJSONObject("data");
                        //成功时返回{"code":0,"msg":"请求成功！","data":{"schema":[{"code":"result","dataType":"STRING","name":"result","description":"result","ordinal":0}],"data":[{"result":"DigitalTwin"}]}}
                        return APIResponse.success(data);
                    } else {
                        Integer code = twinResultJsonObj.getInteger("code");
                        String message = twinResultJsonObj.getString("message");
                        JSONObject data = twinResultJsonObj.getJSONObject("data");
                        //失败时返回：
//                        return APIResponse.failure(code, "引擎执行失败,结果：" + message, data);
                        return APIResponse.failure(code, "引擎执行失败,结果：" + message, "引擎执行失败,结果：" + message);
                    }
                }
            } catch (Exception e) {
                log.error("解析孪生体出参异常", e);
            }

            return apiResponse;

        } catch (Exception e) {
            return APIResponse.failure(-1, "执行失败,原因为：" + resultStr);
        }

    }
}
