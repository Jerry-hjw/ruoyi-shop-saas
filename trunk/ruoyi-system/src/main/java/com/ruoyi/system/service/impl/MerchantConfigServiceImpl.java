  package com.ruoyi.system.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.constant.UserConstants;
import com.ruoyi.common.core.domain.entity.MerchantConfig;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.system.mapper.MerchantConfigMapper;
import com.ruoyi.system.service.MerchantConfigService;
import com.ruoyi.common.utils.sql.SqlScriptExecutor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.PropertySource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import javax.sql.DataSource;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.sql.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

  @PropertySource(value = {"classpath:application-${spring.profiles.active}.yml"})
@Service
public class MerchantConfigServiceImpl extends ServiceImpl<MerchantConfigMapper, MerchantConfig> implements MerchantConfigService {
  @Autowired
  private MerchantConfigMapper merchantConfigMapper;
  private static final Logger logger = LoggerFactory.getLogger(MerchantConfigServiceImpl.class);
  @Resource
  private JdbcTemplate jdbcTemplate;
  @Value("${ruoyi.merchantDBInitSql}")
  private String sqlPath;
  @Value("${spring.datasource.druid.master.url}")
  private String dbUrl;
  @Value("${spring.datasource.druid.master.username}")
  private String dbUsername;
  @Value("${spring.datasource.druid.master.password}")
  private String dbPassword;
  @Value("${spring.datasource.driverClassName}")
  private String driverClassName;

  public List<MerchantConfig> selectMerchantConfigList(MerchantConfig merchantConfig) {
    return merchantConfigMapper.selectMerchantConfigList(merchantConfig);
  }

  public List<MerchantConfig> selectMerchantConfigAll() {
    return merchantConfigMapper.selectMerchantConfigAll();
  }

  public MerchantConfig selectMerchantConfigById(Long merchantConfigId) {
    return merchantConfigMapper.selectMerchantConfigById(merchantConfigId);
  }

  public MerchantConfig selectMerchantConfigByDomainName(String domainName) {
    return merchantConfigMapper.selectMerchantConfigByDomainName(domainName);
  }

  public String checkDomainName(MerchantConfig merchantConfig) {
    Long id = StringUtils.isNull(merchantConfig.getId()) ? -1L : merchantConfig.getId();
    MerchantConfig info = merchantConfigMapper.checkDomainName(merchantConfig.getDomainName());
    if (StringUtils.isNotNull(info) && info.getId().longValue() != id.longValue()) {
      return UserConstants.NOT_UNIQUE;
    }
    return UserConstants.UNIQUE;
  }

  public String checkDbName(MerchantConfig merchantConfig) {
    Long id = StringUtils.isNull(merchantConfig.getId()) ? -1L : merchantConfig.getId();
    MerchantConfig info = merchantConfigMapper.checkDbName(merchantConfig.getDomainName());
    if (StringUtils.isNotNull(info) && info.getId().longValue() != id.longValue()) {
      return UserConstants.NOT_UNIQUE;
    }
    return UserConstants.UNIQUE;
  }

  public int insertMerchantConfig(MerchantConfig merchantConfig) {
    return  merchantConfigMapper.insertMerchantConfig(merchantConfig);
  }

  public int updateMerchantConfig(MerchantConfig merchantConfig) {
    return merchantConfigMapper.updateMerchantConfig(merchantConfig);
  }

  public int updateMerchantConfigStatus(MerchantConfig merchantConfig) {
    return merchantConfigMapper.updateMerchantConfigStatus(merchantConfig);
  }

  public int deleteMerchantConfigs(Long[] merchantConfigIds) {
    return merchantConfigMapper.deleteMerchantConfigByIds(merchantConfigIds);
  }

  public void createDataBase(MerchantConfig merchantConfig) {
    String dropSql = "DROP TABLE IF EXISTS " + merchantConfig.getDbName();
    jdbcTemplate.execute(dropSql);
    String createSql = "CREATE DATABASE IF NOT EXISTS " + merchantConfig.getDbName()
      + " DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci";
    jdbcTemplate.execute(createSql);
  }

  @Async("sqlExecuteExecutor")
  public void runSqlFromAbsolutePath(MerchantConfig merchantConfig) {
    Connection conn = null;
    try {
      logger.info("开始执行SQL脚本，商户: {}, 数据库: {}", merchantConfig.getDomainName(), merchantConfig.getDbName());

      // 创建数据库连接
      conn = SqlScriptExecutor.createMysqlConnection(
        merchantConfig.getDbHost(),
        merchantConfig.getDbPort(),
        merchantConfig.getDbName(),
        merchantConfig.getDbUser(),
        merchantConfig.getDbPwd()
      );

      // 执行SQL文件
      SqlScriptExecutor.executeSqlFile(conn, new File(sqlPath));

      // 新增登录初始用户, 并为初始用户绑定角色
      executeUserRole(conn, merchantConfig.getDomainName());

      logger.info("SQL脚本执行成功，商户: {}", merchantConfig.getDomainName());

      // 更新商户配置状态为成功
      merchantConfig.setCreateDbStatus("2");
      updateMerchantConfigStatus(merchantConfig);
    } catch (Exception e) {
      // 更新商户配置状态为失败
      logger.error("SQL脚本执行失败，商户: {}, 错误: {}", merchantConfig.getDomainName(), e.getMessage(), e);
      merchantConfig.setCreateDbStatus("3");
      try {
        updateMerchantConfigStatus(merchantConfig);
      } catch (Exception updateEx) {
        logger.error("更新商户配置状态失败", updateEx);
      }
    } finally {
      // 确保连接关闭，防止资源泄漏
      if (conn != null) {
        try {
          if (!conn.isClosed()) {
            conn.close();
          }
        } catch (SQLException e) {
          logger.error("关闭数据库连接失败", e);
        }
      }
    }
  }

  private void executeUserRole(Connection conn, String domainName) throws SQLException {
    String userDeleteSql = "DELETE FROM sys_user WHERE id = '1'";
    String insertUserSql = "INSERT INTO sys_user (id, user_name, nick_name, password, status) VALUES ('1', ?, ?, ?, '0')";
    String insertUserRoleSql = "INSERT INTO sys_user_role (user_id, role_id) VALUES ('1', '310')";
    try (Statement stmt = conn.createStatement()) {
      stmt.execute(userDeleteSql);
      try (PreparedStatement pstmt = conn.prepareStatement(insertUserSql)) {
        pstmt.setString(1, domainName + "Admin");
        pstmt.setString(2, domainName + "Admin");
        pstmt.setString(3, SecurityUtils.encryptPassword(domainName + "123456"));
        pstmt.executeUpdate();
      }
      stmt.execute(insertUserRoleSql);
    } catch (SQLException e) {
      logger.error("sql execute failed:\n{}", e);
      throw e;
    }
  }

  @Async("sqlExecuteExecutor")
  @Transactional(rollbackFor = Exception.class)
  public void executeSql(MerchantConfig merchantConfig) {
    String threadName = Thread.currentThread().getName();

    // 创建新数据库
    String dropSql = "DROP TABLE IF EXISTS " + merchantConfig.getDbName();
    jdbcTemplate.execute(dropSql);
    String createSql = "CREATE DATABASE IF NOT EXISTS " + merchantConfig.getDbName()
      + " DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci";
    jdbcTemplate.execute(createSql);

    // 获取新线程资源, 连接新数据库
    String dbName = dbUrl.substring(dbUrl.lastIndexOf("/") + 1, dbUrl.indexOf("?"));
    String newUrl = dbUrl.replace(dbName, merchantConfig.getDbName());
    newUrl = newUrl + "&allowMultiQueries=true";
    DataSource dataSource = buildDataSource(dbUrl);
    JdbcTemplate newJdbc = new JdbcTemplate(dataSource);

    // 创建独立连接，线程独享
    try (
      Connection connection = DriverManager.getConnection(newUrl, dbUsername, dbPassword);
//      Statement statement = connection.createStatement();
    ) {
      // 禁用自动提交
      connection.setAutoCommit(false);
      // 1. 切换到新建的数据库
      newJdbc.execute("USE " + merchantConfig.getDbName());
//      statement.execute("USE " + merchantConfig.getDb_name());

      // 2. 读取 SQL文件（路径为配置文件的merchantDBInitSql参数）
//      File file = new FileSystemResource(sqlPath).getFile();
//      String originSql = readFile(file);

//      FileSystemResource resource = new FileSystemResource(Paths.get(sqlPath));

      InputStream inputStream = new FileInputStream(sqlPath);
      BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8));

      // 3. 处理注释
//      String sqlContent = cleanSql(originSql);

      // 处理不了delimiter

//      ResourceDatabasePopulator populator = new ResourceDatabasePopulator();
//      populator.addScript(resource);
//      populator.setSeparator(";");
//      populator.setContinueOnError(false);
//      populator.setIgnoreFailedDrops(false);
//      populator.setSqlScriptEncoding("UTF-8");
//      populator.execute(dataSource);

//      EncodedResource er = new EncodedResource(resource, "UTF-8");
//      ScriptUtils.executeSqlScript(
//        connection,
//        er,
//        false,
//        true,
//        "--",
//        ";",
//        "/*",
//        "*/"
//      );

//        StringReader reader = new StringReader(originSql);
//        ScriptRunner runner = new ScriptRunner(connection);
//        runner.setAutoCommit(false);
//        runner.setStopOnError(true);
//        runner.setSendFullScript(true);
//        runner.setSendFullScript(false);
//        runner.setDelimiter(";");
//        runner.setFullLineDelimiter(false);
//        runner.runScript(new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8));
//        runner.runScript(reader);

      // 拆分sql执行
      List<String> sqlList = parseSqlWithDelimiter(reader);

//      String sqlContent = FileUtils.readFileToString(new File(sqlPath), StandardCharsets.UTF_8);
//      List<String> sqlList = cleanSql(sqlContent);
//      System.out.println(sqlContent);

      // 5. 逐条执行（稳定、安全）
      for (String sql : sqlList) {
        String trimSql = sql.trim();
        if (!trimSql.isEmpty()) {
//          statement.execute(trimSql);
          newJdbc.execute(trimSql);
        }
      }

      // 提交事务
      connection.commit();

      // 关闭连接

      connection.close();
      // 更新商户配置状态为成功
      merchantConfig.setCreateDbStatus("2");
      updateMerchantConfigStatus(merchantConfig);
      logger.debug(threadName + "【{}】SQL执行完成");
    } catch (SQLException e) {
      // 更新商户配置状态为失败
      merchantConfig.setCreateDbStatus("3");
      updateMerchantConfigStatus(merchantConfig);
      logger.error(threadName + "【{}】SQL执行失败", e);
      // 异常时回滚
      try {
        Connection connection = DriverManager.getConnection(newUrl, dbUsername, dbPassword);
        connection.setAutoCommit(false);
        connection.rollback();
      } catch (Exception rollbackEx) {
        logger.error("事务回滚失败", rollbackEx);
      }

//    } catch (IOException e) {
//      throw new RuntimeException(e);
    } catch (Exception e) {
      // 更新商户配置状态为失败
      merchantConfig.setCreateDbStatus("3");
      updateMerchantConfigStatus(merchantConfig);
      logger.error(threadName + "【{}】SQL执行失败", e);
    }
  }
  /**
   * 清理SQL：去除注释、空行
   */
  private String cleanSql(String sql) {
    return sql.replaceAll("--.*$", "")     // 去掉 -- 注释
      .replaceAll("/\\*[\\s\\S]*?\\*/", "") // 去掉 /* */ 注释
      .trim();

//    String[] sqlArr = cleanSql.split(";");
//    List<String> sqlList = new ArrayList<>();
//    for (String str : sqlArr) {
//      if (str.startsWith("--") || str.endsWith("--") || str.startsWith("#") || str.startsWith("/*") || str.endsWith("*/")) continue;
//      if (str.trim().isEmpty()) continue;
//      sqlList.add(str.trim() + ";");
//    }
//    return sqlList.stream().filter(s -> !s.isEmpty()).collect(Collectors.toList());
  }

  private String readFile(File file) throws IOException {
    StringBuilder sb = new StringBuilder();
    try (BufferedReader br = new BufferedReader(new FileReader(file))) {
      String line;
      while ((line = br.readLine()) != null) {
        sb.append(line).append("\n");
      }
    }
    return sb.toString();
  }
  /**
   * 解析 SQL：处理注释、DELIMITER、分号
   */
  private List<String> parseSqlWithDelimiter(BufferedReader reader) throws Exception {
    List<String> result = new ArrayList<>();
    StringBuilder currentSql = new StringBuilder();
    String delimiter = ";"; // 默认分隔符
    String line;

    while ((line = reader.readLine()) != null) {
      String trimLine = line.trim();

      // 1. 跳过注释、空行
      if (trimLine.isEmpty() || trimLine.contains("--") || trimLine.startsWith("#")) {
        continue;
      }
      // 跳过 /* 开头 和 */ 结尾的块注释
      if (trimLine.contains("/*") || trimLine.contains("*/") ||  trimLine.contains("*/;")) {
        continue;
      }

      // 2. 处理 DELIMITER 命令
      if (trimLine.toUpperCase().contains("DELIMITER")) {
        List<String> list = Arrays.asList(trimLine.split("DELIMITER"));
        delimiter = !list.isEmpty() ? list.get(list.size() - 1) : ";;";
        continue;
      }

      // 3. 拼接 SQL
      currentSql.append(line).append("\n");


      // 4. 判断是否到达语句结束符
      if (trimLine.endsWith(delimiter)) {
        String sql = currentSql.toString()
          .replace("ELSEIF", "ELSE IF")
          .replace(delimiter, "") // 移除结束符
          .trim();
        if (!sql.isEmpty()) {
          result.add(sql);
        }
        currentSql.setLength(0);
      }
    }

    return result;
  }
  // 构建数据源
  private DataSource buildDataSource(String url) {
    DriverManagerDataSource dataSource = new DriverManagerDataSource();
    dataSource.setDriverClassName(driverClassName);
    dataSource.setUrl(url);
    dataSource.setUsername(dbUsername);
    dataSource.setPassword(dbPassword);
    return dataSource;
  }
}
