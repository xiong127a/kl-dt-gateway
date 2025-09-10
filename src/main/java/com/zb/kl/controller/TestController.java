package com.zb.kl.controller;

import com.zb.kl.common.APIResponse;
import com.zb.kl.service.TwinServiceRoundRobinService;
import com.zb.kl.util.OkHttpCli;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@Slf4j
@Api(value = "测试接口",tags = "测试接口")
@RestController
@RequestMapping("/test")
public class TestController {

    @Resource
    private OkHttpCli okHttpCli;
    @Resource
    private TwinServiceRoundRobinService roundRobinService;

    @GetMapping("/index")
    public String index(){
        return "gateway-client";
    }

    @ApiOperation(value = "GET请求测试",notes = "GET请求测试")
    @ApiImplicitParams({
        @ApiImplicitParam(paramType = "query",name = "id",value = "主键id",dataType = "String",required = true,example = "1e5f443fd27e46bc93569155613ffc60")
    })
    @GetMapping(value = "/getTest")
    public APIResponse getTest() {
        String url = "https://www.baidu.com/";
        String message = null;
        try {
            return okHttpCli.doGet(url);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    @GetMapping("/agentCard")
    public String agentCard(){

        return """
                {
                  "capabilities": {
                    "streaming": true
                  },
                  "defaultInputModes": [
                    "text"
                  ],
                  "defaultOutputModes": [
                    "text"
                  ],
                  "description": "基于自然语言的Excel文件数据分析 Agent。",
                  "name": "Excel Analysis",
                  "preferredTransport": "JSONRPC",
                  "protocolVersion": "0.3.0",
                  "skills": [
                    {
                      "description": "基于自然语言的Excel文件数据分析 Agent。可对Excel文件数据进行统计、趋势分析、指标计算。",
                      "examples": [
                        "分析 file://mnt/商品销售明细.xlsx 各地区的销售额和利润，需要显示地区名称、总销售额、总利润以及平均利润率（利润/销售额）?",
                        "file://mnt/sales.xlsx Show monthly sales trend for the last 2 years, including year-month, total orders and average order value?"
                      ],
                      "id": "excel analysis",
                      "inputModes": [
                        "text/plain"
                      ],
                      "name": "excel analysis",
                      "outputModes": [
                        "text/plain"
                      ],
                      "tags": [
                        "excel",
                        "analysis"
                      ]
                    }
                  ],
                  "supportsAuthenticatedExtendedCard": true,
                  "url": "http://192.168.6.104:7667/kunlun/a2a/api/17060192942944/entity/ENTITY_test2/userid/2025",
                  "version": "1.0.0"
                }
                """;
    }

    @Resource
    OkHttpClient okHttpClient;

    public String execute() {
        Request request = new Request.Builder()
                .url("http://192.168.6.104:8081/kl-dt-gateway/test/agentCard")
                .build();

        try (Response response = okHttpClient.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                log.error("请求出错{}", response);
                return null;
            }

            ResponseBody body = response.body();
            if (null == body) {
                log.error("请求A2A实例未返回结果");
                return null;
            }
            return body.toString();
        } catch (Exception e) {
            log.error("请求A2A实例出错", e);
            return null;
        }
    }

}
