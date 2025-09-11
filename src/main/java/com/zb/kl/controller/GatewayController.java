package com.zb.kl.controller;

import com.zb.kl.common.APIResponse;
import com.zb.kl.kldtcommons.entity.dto.EngineMethodInvokeParamDto;
import com.zb.kl.kldtcommons.entity.dto.RequestParamDto;
import com.zb.kl.kldtcommons.utils.response.Response;
import com.zb.kl.model.dto.DataSourceParamDTO;
import com.zb.kl.service.GatewayService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Map;

@Slf4j
@Api(value = "网关接口", tags = "网关接口")
@RestController
@CrossOrigin(origins = "*", allowedHeaders = "*", methods = {RequestMethod.POST})
@RequestMapping("/gateway")
public class GatewayController {

    @Resource
    private GatewayService gatewayService;

    /**
     * 通过twinCode初始化孪生体实体
     * @param requestParamDto
     * @return
     */
    @ApiOperation(value = "通过twinCode初始化孪生体实体", notes = "通过twinCode初始化孪生体实体")
    @PostMapping("/initTwinServiceByTwinCode")
    public APIResponse initTwinServiceByTwinCode(@RequestBody RequestParamDto requestParamDto) {
        return gatewayService.initTwinServiceByTwinCode(requestParamDto);
    }

    /**
     * 调用孪生体实体服务
     * @param abilitycode
     * @param twincode
     * @param entitycode
     * @param servicecode
     * @return
     */
    @ApiOperation(value = "调用孪生体实体服务", notes = "调用孪生体实体服务")
    @PostMapping("/{abilitycode}/twin/{twincode}/entity/{entitycode}/service/{servicecode}")
    public Object executeTwinBody(@PathVariable("abilitycode") String abilitycode, @PathVariable("twincode") String twincode,
                                  @PathVariable("entitycode") String entitycode, @PathVariable("servicecode") String servicecode,
                                  @RequestBody Map<String, Object> params, HttpServletRequest request, HttpServletResponse response) {
        return gatewayService.executeTwinBody(abilitycode, twincode, entitycode, servicecode, params, request, response);
    }

    @ApiOperation(value = "调用模型服务接口")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "params", value = "服务执行参数", required = true, paramType = "body"),
            @ApiImplicitParam(name = "abilitycode", value = "能力中心编码", paramType = "path"),
            @ApiImplicitParam(name = "twincode", value = "孪生体编码", paramType = "path"),
            @ApiImplicitParam(name = "entitycode", value = "实体编码", paramType = "path"),
            @ApiImplicitParam(name = "propcode", value = "孪生体属性编码", paramType = "path"),
            @ApiImplicitParam(name = "function", value = "服务编码", paramType = "path"),
            @ApiImplicitParam(name = "Accept", value = "请求头", paramType = "header", example = "text/event-stream"),
    })
    @PostMapping("/{abilitycode}/twin/{twincode}/entity/{entitycode}/prop/{propcode}/function/{function}")
    public Object executeModelService(@PathVariable("abilitycode") String abilitycode,
                                      @PathVariable("twincode") String twincode,
                                      @PathVariable("entitycode") String entitycode,
                                      @PathVariable("propcode") String propCode,
                                      @PathVariable("function") String function,
                                      @RequestBody Map<String, Object> params,
                                      @RequestHeader(name = "Accept", required = false) String accept) {
        return gatewayService.executeModelService(abilitycode, twincode, entitycode, propCode, function, params, accept);
    }

    /**
     * 初始化数据源服务
     * 放缓存、绑定IP
     * @param request
     * @return
     */
    @ApiOperation(value = "初始化数据源服务", notes = "初始化数据源服务")
    @PostMapping("/initDatasourceService")
    public APIResponse initDatasourceService(@RequestBody DataSourceParamDTO request) {
        return gatewayService.initDatasourceService(request);
    }

    /**
     * 销毁数据源服务
     * @param request
     * @return
     */
    @ApiOperation(value = "销毁数据源服务", notes = "销毁数据源服务")
    @PostMapping("/destroyDatasourceService")
    public APIResponse destroyDatasourceService(@RequestBody DataSourceParamDTO request) {
        return gatewayService.destroyDatasourceService(request);
    }

    /**
     * 调用数据源服务
     * @param datasourceInstanceId
     * @param serviceCode
     * @return
     */
    @ApiOperation(value = "调用数据源服务", notes = "调用数据源服务")
    @PostMapping("/datasource/{datasourceInstanceId}/Services/{serviceCode}")
    public APIResponse executeDataSourceService(@PathVariable("datasourceInstanceId") String datasourceInstanceId,
                                                @PathVariable("serviceCode") String serviceCode,
                                                @RequestBody Map<String, Object> params) {
        return gatewayService.executeDataSourceService(datasourceInstanceId, serviceCode, params);
    }

    /**
     * 调用资源服务执行方法
     * @param resourcecode
     * @param servicecode
     * @return
     */
    @ApiOperation(value = "调用资源服务执行方法", notes = "调用资源服务执行方法")
    @PostMapping("/resource/{resourcecode}/service/{servicecode}")
    public APIResponse executeResources(@PathVariable("resourcecode") String resourcecode, @PathVariable("servicecode") String servicecode,
                                        @RequestBody(required = false) Map<String, Object> params) {
        return gatewayService.executeResources(resourcecode, servicecode, params);
    }

    /**
     * engine服务方法调用，不涉及孪生体,普通方法
     * @param request
     * @return
     */
    @ApiOperation(value = "engine服务接口调用", notes = "engine服务方法调用")
    @PostMapping("/engineMethodInvoke")
    public APIResponse engineMethodInvoke(@RequestBody EngineMethodInvokeParamDto request) {
        return gatewayService.engineMethodInvoke(request);
    }

//    /**
//     *
//     * 数字线程执行时通过网关调用接口-区分数字线程，不用了，现在服务不区分数字线程了
//     * @param  requestParamDto
//     * {
//     *   "flowId": 101,
//     *   "method": "demo/digitalTwin/create",
//     *   "port": "7667",
//     *   "params": "{\"flowId\":1,\"twinId\":\"DigitalTwin-2\",\"twinName\":\"twinbody2\"}",
//     *   "requestType": "POST",
//     *   "twinId": "1001"
//     * }
//     * @return
//     * {
//     *   "code": 0,
//     *   "success": true,
//     *   "failed": false,
//     *   "msg": "请求成功！",
//     *   "data": "" //返回数据从data中取
//     * }
//     */
    /*@ApiOperation(value = "孪生体网关接口调用",notes = "POST请求测试")
    @PostMapping("/invoke")
    public APIResponse invoke(@RequestBody RequestParamDto requestParamDto) {
        return gatewayService.invoke(requestParamDto);
    }*/

    @Operation(summary = "孪生体服务接口", description = "执行孪生体实体服务接口")
    @PostMapping(value = "/twin/{twinCode}/stream/put", consumes = {MediaType.MULTIPART_FORM_DATA_VALUE})
    public Object invokeDigitalTwinStreamService(@RequestPart(value = "file", required = false) MultipartFile file,
                                                 @RequestPart(value = "params", required = false) Map<String, Object> params,
                                                 @PathVariable("twinCode") String twinCode,
                                                 HttpServletResponse response) {
        return gatewayService.executeStreamPut(twinCode, file, params);
    }

}
