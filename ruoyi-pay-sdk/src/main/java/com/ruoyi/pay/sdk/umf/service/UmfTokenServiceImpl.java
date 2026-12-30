package com.ruoyi.pay.sdk.umf.service;

import com.ruoyi.pay.sdk.umf.model.UmfToken;
import org.springframework.stereotype.Service;

/**
 * umf token service implements
 *
 * @author yuelong.liang
 */
@Service("umfTokenService")
public class UmfTokenServiceImpl implements IUmfTokenService {

    @Override
    public UmfToken get() {
        return new UmfToken();
    }
}
