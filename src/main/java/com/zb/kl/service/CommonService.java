package com.zb.kl.service;

import java.util.List;
import java.util.Map;

/**
 * @date 2024/11/8 11:23
 * @author chenghuikang
 * @version 1.0
 * @description
 **/
public interface CommonService {
    List<String> getAllDataType(Integer type);

    Map<String, Object> validateStrict(String script);
}
