//package com.ruoyi.erp;
//
//import com.ruoyi.RuoYiApplication;
//import com.ruoyi.erp.common.enums.CapitalPoolResultEnums;
//import com.ruoyi.erp.mapper.ErpCapitalPoolMapper;
//import com.ruoyi.erp.service.impl.ErpCapitalPoolServiceImpl;
//import javafx.util.Pair;
//import lombok.extern.slf4j.Slf4j;
//import org.junit.Before;
//import org.junit.Test;
//import org.junit.jupiter.api.Assertions;
//import org.junit.runner.RunWith;
//import org.springframework.boot.test.context.SpringBootTest;
//import org.springframework.test.context.junit4.SpringRunner;
//
//import javax.annotation.Resource;
//import java.math.BigDecimal;
//import java.math.RoundingMode;
//import java.util.ArrayList;
//import java.util.List;
//import java.util.Random;
//import java.util.concurrent.CountDownLatch;
//
//import static java.lang.System.currentTimeMillis;
//
//
//@Slf4j
//@RunWith(SpringRunner.class)
//@SpringBootTest(classes = RuoYiApplication.class)
//public class ErpCapitalPoolServiceTest {
//
//    // 并发数
//    private static final int COUNT = 500;
//
//   /* @Resource
//    private IErpCapitalPoolService erpCapitalPoolService;*/
//
//    @Resource
//    private ErpCapitalPoolServiceImpl erpCapitalPoolService;
//
//    @Resource
//    private ErpCapitalPoolMapper erpCapitalPoolMapper;
//
//
//    private CountDownLatch latch = new CountDownLatch(COUNT);
//    private List<Thread> transferThreads = new ArrayList<>();
//    private List<Pair<Integer, Integer>> transferAccounts = new ArrayList<>();
//
//    /*@Before
//    public void setUp() {
//        Random random = new Random(currentTimeMillis());
//        transferThreads.clear();
//        transferAccounts.clear();
//
//        for (int i = 0; i < COUNT; i++) {
//            int from = random.nextInt(10) + 1;
//            int to;
//            do{
//                to = random.nextInt(10) + 1;
//            } while (from == to);
//            transferAccounts.add(new Pair<>(from, to));
//        }
//        log.info("@BeforeEach run");
//    }
//
//    *//**
//     * 测试悲观锁
//     *//*
//    @Test
//    public void transferByPessimisticLock() throws Throwable {
//        for (int i = 0; i < COUNT; i++) {
//            transferThreads.add(new Transfer(i,true));
//        }
//        for (Thread t : transferThreads) {
//            t.start();
//        }
//        latch.await();
//
//        Assertions.assertEquals(erpCapitalPoolMapper.getSumBalance(),
//                BigDecimal.valueOf(10000).setScale(2, RoundingMode.HALF_UP));
//    }
//
//
//    *//**
//     * 转账线程
//     *//*
//    class Transfer extends Thread {
//        int index;
//        boolean isPessimistic;
//
//        Transfer(int i, boolean b) {
//            index = i;
//            isPessimistic = b;
//        }
//        @Override
//        public void run() {
//            BigDecimal value = BigDecimal.valueOf(
//                    new Random(currentTimeMillis()).nextFloat() * 100
//            ).setScale(2, RoundingMode.HALF_UP);
//
//
//            CapitalPoolResultEnums result = CapitalPoolResultEnums.FAILED;
//            int fromId = transferAccounts.get(index).getKey(),
//                    toId = transferAccounts.get(index).getValue();
//            try {
////                if (isPessimistic) {
////                    result = erpCapitalPoolService.transferPessimistic(fromId, toId, value);
////                } else {
////                   // result = erpCapitalPoolService.transferOptimistic(fromId, toId, value);
////                }
//            } catch (Exception e) {
//                log.error(e.getMessage());
//            } finally {
//                if (result == CapitalPoolResultEnums.SUCCESS) {
//                    log.info(String.format("Transfer %f from %d to %d success", value, fromId, toId));
//                }
//                latch.countDown();
//            }
//        }
//    }*/
//}
