package com.zb.kl.service;

import com.zb.kl.common.APIResponse;
import com.zb.kl.model.dto.DigitalThreadStartDTO;

/**
 * 数字线程相关
 **/
public interface DigitalThreadService {
    /**
     * 通过数字线程code执行数字线程
     *
     * @param request
     * @return
     */
    APIResponse<Object> startDigitalThreadByCode(DigitalThreadStartDTO request);
}
