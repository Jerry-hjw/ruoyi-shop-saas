package com.ruoyi.smc.api.tools;

import com.ruoyi.smc.model.SmcCategoryListModel;
import com.ruoyi.smc.service.ISmcCategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class SmcCategoryApiTools extends SmcBaseTools{

    @Autowired
    private ISmcCategoryService categoryService;

    public List<SmcCategoryListModel> getCategoryList(){
        List<SmcCategoryListModel> list= categoryService.getCategoryList(0L);
        for (SmcCategoryListModel obj : list) {
            obj.setSubList(categoryService.getCategoryList(obj.getCategoryId()));
        }
        return  list;
    }

}
