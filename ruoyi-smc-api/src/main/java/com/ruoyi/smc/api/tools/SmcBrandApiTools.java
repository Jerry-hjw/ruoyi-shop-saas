package com.ruoyi.smc.api.tools;

import com.ruoyi.smc.model.SmcBrandListModel;
import com.ruoyi.smc.service.ISmcBrandService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class SmcBrandApiTools extends SmcBaseTools{

    @Autowired
    private ISmcBrandService brandService;

    public List<SmcBrandListModel> getBrands(){
        return brandService.getBrands();
    }
}
