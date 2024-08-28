package com.zb.kl.controller;

import com.zb.kl.common.APIResponse;
import com.zb.kl.service.TwinServiceRoundRobinService;
import com.zb.kl.util.OkHttpCli;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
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

}
