change log
部署失败

## 修改RuoYi功能       

* ORM框架 使用 Mybatis-Plus 简化CRUD
* Bean简化 使用 Lombok 简化 get set toString 等等
* 容器改动 Tomcat 改为 并发性能更好的 undertow
* 代码生成模板 改为适配 Mybatis-Plus 的代码

## 平台简介

* 前端采用Vue、Element UI。
* 后端采用Spring Boot、Spring Security、Redis & Jwt。
* 权限认证使用Jwt，支持多终端认证系统。
* 支持加载动态权限菜单，多方式轻松权限控制。
* 高效率开发，使用代码生成器可以一键生成前后端代码。
* 提供了一个Oracle版本[RuoYi-Vue-Oracle](https://github.com/yangzongzhuan/RuoYi-Vue-Oracle)，保持同步更新。
* 不分离版本，请移步[RuoYi](https://gitee.com/y_project/RuoYi)，微服务版本，请移步[RuoYi-Cloud](https://gitee.com/y_project/RuoYi-Cloud)
* 感谢[Vue-Element-Admin](https://github.com/PanJiaChen/vue-element-admin)，[eladmin-web](https://gitee.com/elunez/eladmin-web?_from=gitee_search)。
* 阿里云优惠券：[点我进入](https://www.aliyun.com/minisite/goods?userCode=brki8iof&share_source=copy_link)，腾讯云优惠券：[点我领取](https://cloud.tencent.com/redirect.php?redirect=1025&cps_key=__REDACTED_SECRET__)&nbsp;&nbsp;

## 内置功能

1.  用户管理：用户是系统操作者，该功能主要完成系统用户配置。
2.  部门管理：配置系统组织机构（公司、部门、小组），树结构展现支持数据权限。
3.  岗位管理：配置系统用户所属担任职务。
4.  菜单管理：配置系统菜单，操作权限，按钮权限标识等。
5.  角色管理：角色菜单权限分配、设置角色按机构进行数据范围权限划分。
6.  字典管理：对系统中经常使用的一些较为固定的数据进行维护。
7.  参数管理：对系统动态配置常用参数。
8.  通知公告：系统通知公告信息发布维护。
9.  操作日志：系统正常操作日志记录和查询；系统异常信息日志记录和查询。
10. 登录日志：系统登录日志记录查询包含登录异常。
11. 在线用户：当前系统中活跃用户状态监控。
12. 定时任务：在线（添加、修改、删除)任务调度包含执行结果日志。
13. 代码生成：前后端代码的生成（java、html、xml、sql）支持CRUD下载 。
14. 系统接口：根据业务代码自动生成相关的api接口文档。
15. 服务监控：监视当前系统CPU、内存、磁盘、堆栈等相关信息。
16. 在线构建器：拖动表单元素生成相应的HTML代码。
17. 连接池监视：监视当前系统数据库连接池状态，可进行分析SQL找出系统性能瓶颈。

## 在线体验

- admin/admin123  
- 陆陆续续收到一些打赏，为了更好的体验已用于演示服务器升级。谢谢各位小伙伴。

演示地址：http://vue.ruoyi.vip  
文档地址：http://doc.ruoyi.

## 开发计划

1.  ruoyi-admin : 基础后台管理系统模块(R)
2.  ruoyi-common: 基础工具类(R)
3.  ruoyi-framework: 框架核心(R)
4.  ruoyi-generator: 代码生成器
5.  ruoyi-system: 后台管理模块的系统代码(R)
6.  ruoyi-ui : ui界面(R)
7.  ruoyi-quartz: 定时任务
8.  ruoyi-demo:示例模块
9.  ruoyi-search : 全文检索
10. ruoyi-mq : 消息队列 queue-notify rabbitmq
11. ruoyi-lock : 锁 单机锁 分布式锁
12. ruoyi-cache: 缓存 ecache redis
13. ruoyi-oss: 文件上传存储服务 minio 阿里云OSS 腾讯云COS 七牛云
14. ruoyi-websocket:websocket服务
15. ruoyi-mail:邮件服务
16. ruoyi-db:数据库结构生成 screw
17. ruoyi-swagger: 文档生成服务 swagger，knife4j
18. ruoyi-tx : 交易支付系统
19. ruoyi-mall:商城系统
20. ruoyi-oa: 工作流
21. ruoyi-cms:内容管理系统
22. ruoyi-wechat-mp:微信公众号系统
23. ruoyi-pay-sdk : 依赖 ijpay https://javen205.gitee.io/ijpay/
24. ruoyi-delivery-sdk : 各种快递接口


erp参考：
iBizEAM ： https://gitee.com/ibizlab/iBizEAM
Saas ERP 简云平台管理 ： https://gitee.com/hy417393356/saas-java
华夏ERP ： https://gitee.com/jishenghua/JSH_ERP
