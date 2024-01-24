package com.zb.kl.controller;

import com.zb.kl.util.OkHttpCli;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@Api(value = "测试接口",tags = "测试接口")
@RestController
@RequestMapping("/test")
public class TestController {

    @Autowired
    private OkHttpCli okHttpCli;

    @RequestMapping("/index")
    public String index(){
        return "gateway-client";
    }

    @ApiOperation(value = "GET请求测试",notes = "GET请求测试")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query",name = "id",value = "主键id",dataType = "String",required = true,example = "1e5f443fd27e46bc93569155613ffc60")
    })
    @GetMapping(value = "/getTest")
    public String getTest() {
        String url = "https://www.baidu.com/";
        String message = okHttpCli.doGet(url);
        return message;
    }

}
