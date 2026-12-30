package com.ruoyi.quartz.task;

import com.alibaba.fastjson.JSONObject;
import com.ruoyi.RuoYiApplication;
import com.ruoyi.shop.service.IShopProductService;
import lombok.extern.slf4j.Slf4j;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.test.context.junit4.SpringRunner;

import javax.annotation.Resource;
import java.util.concurrent.atomic.AtomicReference;

/**
 * @description:
 * @author: genlin.Li
 * @create: 2023-09-11 16:44
/* **/
@RunWith(SpringRunner.class)
@SpringBootTest(classes = RuoYiApplication.class)
@Slf4j
public class ShopChangeExchangeTaskTest {

    @Resource
    private ShopChangeExchangeTask shopChangeExchangeTask;

    @Resource
    private ThreadPoolTaskExecutor executor;
    @Resource
    private  IShopProductService shopProductService;

   /* @Test
    public void test7() {
        long startTime = System.currentTimeMillis();
        List<ShopChangeExchangeTaskModel> productPrices = shopProductService.getProductPrices(0, 200, 2, 65L, "HKD");
        productPrices.forEach(System.out::println);
        long lfTime = System.currentTimeMillis()-startTime;
        System.out.println(lfTime);

    }*/

   /* @Test
    public void test6() {
        long startTime = System.currentTimeMillis();
        Integer count = shopProductService.getProductPricesCount(2, 65L, "HKD");
        System.out.println(count);
        long lfTime = System.currentTimeMillis()-startTime;
        System.out.println(lfTime);

    }*/

    /*@Test
    public void test5() {
        Integer count = shopProductService.getProductPricesCount(2, 65L, "HKD");
        int loopNum = count / 200;
        loopNum = count % 200 > 0 ? (loopNum + 1) : loopNum;
        Map<Integer, List<ShopChangeExchangeTaskModel>> map = new ConcurrentHashMap<>(2);
        map.put(1, new ArrayList<>());
        map.put(2, new ArrayList<>());
        for (int i = 0; i < loopNum; i++) {
            int finalI = i;
            CompletableFuture.runAsync(() -> {
                List<ShopChangeExchangeTaskModel> productPrices = shopProductService.getProductPrices(
                        finalI*200,
                        200,
                        2,
                        65L,
                        "HKD");
                productPrices.forEach(item -> {
                    if (item.getProductId().equals(25197L)) {
                        log.info("ThreadName:{}", Thread.currentThread().getName());
                        log.info("product:{}", item.toString());
                        log.info("currenPage:{}", finalI);
                    }
                });

            }, executor);

        }
    }*/

    @Test
    public void test1() {
        shopChangeExchangeTask.changPrice();
    }


    @Test
    public void test2() {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("1", 996);
        jsonObject.put("2", 227);
        jsonObject.put("3", 965);
        System.out.println(jsonObject);


    }


    @Test
    public void test3() {
        for (int i = 0; i < 10; i++) {
            executor.execute(()-> System.out.println("aaaaa"));
        }
    }

    @Test
    public void test4() {
        AtomicReference<Integer> sum = new AtomicReference<>(0);
        for (int i = 0; i < 10; i++) {
            int finalI = i;
            executor.execute(()->{
                System.out.println("aaaaa"+finalI);
                sum.updateAndGet(v -> v + finalI);
            });
        }
        System.out.println(sum);
    }
}
