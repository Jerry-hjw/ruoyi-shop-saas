package com.ruoyi.quartz.task;


import com.ruoyi.RuoYiApplication;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

/**
 * @author 赖俊旭
 * @date 2020/11/15 22:16
 * @veision 1.0
 */
@RunWith(SpringRunner.class)
@SpringBootTest(classes = RuoYiApplication.class)
public class TestDownload {

    @Autowired
    private RyTask task;


   /* @Test
    public void testDownload(){
        task.download();
    }*/

}
