package com.ruoyi.smc.api.tools;

import com.ruoyi.smc.model.SmcAdvertisementModel;
import com.ruoyi.smc.service.ISmcAdvertisementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class SmcAdvertisementApiTools extends SmcBaseTools{

    @Autowired
    private ISmcAdvertisementService advertisementService;

    public List<SmcAdvertisementModel> getAdvertisementList(){
        return advertisementService.getList();
    }
}
