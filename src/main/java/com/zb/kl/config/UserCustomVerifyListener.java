package com.zb.kl.config;

import com.appleyk.core.ex.CommonException;
import com.appleyk.core.listener.ACustomVerifyListener;
import com.appleyk.core.model.LicenseExtraParam;
import org.springframework.stereotype.Component;

/**
 * @Author: wyt
 * @CreateTime: 2025-04-23  17:38
 * @Description: TODO
 */
@Component
public class UserCustomVerifyListener extends ACustomVerifyListener {
    @Override
    public boolean verify(LicenseExtraParam licenseExtraParam) throws CommonException {
        System.out.println("自定义验证监听器 = "+licenseExtraParam.toString());
        return true;
    }
}
