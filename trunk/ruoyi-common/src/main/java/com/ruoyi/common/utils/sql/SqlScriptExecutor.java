package com.ruoyi.common.utils.sql;

import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.jdbc.ScriptRunner;
import org.springframework.beans.factory.annotation.Value;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.sql.*;
import java.util.*;
import java.util.regex.*;

/**
 * 支持 DELIMITER ;; / DELIMITER $$ / CREATE FUNCTION / CREATE PROCEDURE
 *
 * DELIMITER ;; 关键：
 *   块内普通语句末尾是单个 ";"，块结束符是 ";;"
 *   用 trimmedLine.endsWith(delimiter) 精确匹配 —— 单个 ";" 不满足 endsWith(";;")
 */
@Slf4j
public class SqlScriptExecutor {
    private static final Pattern DELIMITER_PATTERN =
            Pattern.compile("^\\s*DELIMITER\\s+(\\S+)\\s*$", Pattern.CASE_INSENSITIVE);

    // ── 建立连接 ──────────────────────────────────────────────────────────────

    public static Connection createMysqlConnection(String host, String port, String database, String username, String password) {
//        String dbName = dbUrl.substring(dbUrl.lastIndexOf("/") + 1, dbUrl.indexOf("?"));
//        String url = dbUrl.replace(dbName, database);
//        url = url + "&allowPublicKeyRetrieval=true&allowMultiQueries=true";
      String url = String.format(
        "jdbc:mysql://%s:%s/%s?useUnicode=true&characterEncoding=UTF-8"
          + "&useSSL=false&allowPublicKeyRetrieval=true"
          + "&serverTimezone=Asia/Shanghai&allowMultiQueries=true",
        host, port, database);
      Connection conn = null;
      try {
        conn = DriverManager.getConnection(url, username, password);
        conn.setAutoCommit(true);
      } catch (SQLException e) {
        throw new RuntimeException(e);
      }
      return conn;
    }

    // ── 对外入口 ──────────────────────────────────────────────────────────────

    public static void executeSqlFile(Connection conn, File sqlFile)
            throws IOException, SQLException {
        executeRawSql(conn, readFile(sqlFile));
    }

    public static void executeSqlFile(Connection conn, String path)
            throws IOException, SQLException {
        executeSqlFile(conn, new File(path));
    }

    // ── 分路执行 ──────────────────────────────────────────────────────────────

    static void executeRawSql(Connection conn, String rawSql) throws SQLException {
        List<Segment> segments = splitSegments(rawSql);

        // 普通段 → ScriptRunner
        StringBuilder nb = new StringBuilder();
        for (Segment s : segments) if (!s.isDelimiterBlock) nb.append(s.sql).append("\n");
        String normal = nb.toString().trim();
        if (!normal.isEmpty()) runWithScriptRunner(conn, normal);

        // DELIMITER 块 → JDBC Statement（整体发送，不截断）
        for (Segment s : segments) if (s.isDelimiterBlock) runWithStatement(conn, s.sql);
    }

    // ── splitSegments ─────────────────────────────────────────────────────────
    //
    //  DELIMITER ;; 场景下逐行处理示意：
    //
    //  DELIMITER ;;                     → 开启块，delimiter=";;"
    //  CREATE FUNCTION f() RETURNS INT  → blockBuf 追加（不含 ";;"）
    //  BEGIN                            → blockBuf 追加
    //    DECLARE x INT;                 → endsWith(";;")? NO  → blockBuf 追加（保留内部;）
    //    SET x = 1;                     → endsWith(";;")? NO  → blockBuf 追加
    //    RETURN x;                      → endsWith(";;")? NO  → blockBuf 追加
    //  END;;                            → endsWith(";;")? YES → 去掉";;"，追加"END"
    //  DELIMITER ;                      → 关闭块，flush blockBuf → JDBC Statement
    //
    static List<Segment> splitSegments(String rawSql) {
        List<Segment> result = new ArrayList<>();
        String[] lines = rawSql.split("\\r?\\n", -1);

        String delimiter = ";";
        boolean inBlock  = false;
        StringBuilder normalBuf = new StringBuilder();
        StringBuilder blockBuf  = new StringBuilder();

        for (String line : lines) {
            Matcher m = DELIMITER_PATTERN.matcher(line);

            if (m.matches()) {
                String newDelim = m.group(1);  // 例如 ";;" 或 "$$" 或 ";"

                if (";".equals(newDelim)) {
                    // DELIMITER ; → 关闭块
                    if (inBlock) {
                        String body = stripTrailing(blockBuf.toString().trim(), delimiter);
                        if (!body.isEmpty()) result.add(new Segment(body, true));
                        blockBuf.setLength(0);
                        inBlock = false;
                    }
                    delimiter = ";";
                } else {
                    // DELIMITER <X> → 开启块，先保存普通 SQL
                    String pending = normalBuf.toString().trim();
                    if (!pending.isEmpty()) { result.add(new Segment(pending, false)); normalBuf.setLength(0); }
                    delimiter = newDelim;
                    inBlock   = true;
                    blockBuf.setLength(0);
                }
                continue; // DELIMITER 指令行本身不入 buffer
            }

            if (inBlock) {
                String trimmed = line.trim();

                // ★ 核心判断 ★
                // delimiter=";;" → "DECLARE x INT;" .endsWith(";;") = false ✓ 不截断
                //                   "END;;"          .endsWith(";;") = true  ✓ 识别块尾
                // delimiter="$$" → "END$$"           .endsWith("$$") = true  ✓
                if (trimmed.endsWith(delimiter)) {
                    // 去掉末尾分隔符，保留语句内容
                    String body = trimmed.substring(0, trimmed.length() - delimiter.length()).trim();
                    if (!body.isEmpty()) blockBuf.append(body).append("\n");
                } else {
                    blockBuf.append(line).append("\n");
                }
            } else {
                normalBuf.append(line).append("\n");
            }
        }

        // 文件末尾兜底
        String tailBlock  = blockBuf.toString().trim();
        String tailNormal = normalBuf.toString().trim();
        if (!tailBlock.isEmpty())  result.add(new Segment(stripTrailing(tailBlock, delimiter), true));
        if (!tailNormal.isEmpty()) result.add(new Segment(tailNormal, false));

        return result;
    }

    static String stripTrailing(String sql, String delimiter) {
        if (!";".equals(delimiter) && sql.endsWith(delimiter))
            return sql.substring(0, sql.length() - delimiter.length()).trim();
        return sql;
    }

    // ── 路径 A：ScriptRunner ──────────────────────────────────────────────────

    private static void runWithScriptRunner(Connection conn, String sql) {
        ScriptRunner runner = new ScriptRunner(conn);
        runner.setStopOnError(true);
        runner.setAutoCommit(true);
        runner.setSendFullScript(false);
        runner.setDelimiter(";");
        runner.setFullLineDelimiter(false);
        runner.setLogWriter(new PrintWriter(new Slf4jWriter(log, false)));
        runner.setErrorLogWriter(new PrintWriter(new Slf4jWriter(log, true)));
        try (Reader r = new StringReader(sql)) { runner.runScript(r); }
        catch (Exception e) { throw new RuntimeException("ScriptRunner failed", e); }
    }

    // ── 路径 B：JDBC Statement（整体执行，内部 ; 不截断）────────────────────

    private static void runWithStatement(Connection conn, String sql) throws SQLException {
        log.info("JDBC Statement → DELIMITER block ({} chars)", sql.length());
        try (Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            log.error("DELIMITER block failed:\n{}", sql);
            throw e;
        }
    }

    // ── 工具 ──────────────────────────────────────────────────────────────────

    private static String readFile(File file) throws IOException {
        if (!file.exists()) throw new IOException("Not found: " + file);
        try (InputStream is = new FileInputStream(file)) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[8192]; int n;
            while ((n = is.read(buf)) != -1) out.write(buf, 0, n);
            return out.toString(StandardCharsets.UTF_8.name());
        }
    }

    private static class Segment {
        final String sql; final boolean isDelimiterBlock;
        Segment(String s, boolean b) { sql = s; isDelimiterBlock = b; }
    }

    private static class Slf4jWriter extends Writer {
        private final org.slf4j.Logger log; private final boolean err;
        private final StringBuilder buf = new StringBuilder();
        Slf4jWriter(org.slf4j.Logger log, boolean err) { this.log=log; this.err=err; }
        @Override public void write(char[] cbuf, int off, int len) {
            buf.append(cbuf, off, len);
            int idx;
            while ((idx = buf.indexOf("\n")) >= 0) {
                String l = buf.substring(0, idx).trim(); buf.delete(0, idx+1);
                if (!l.isEmpty()) { if (err) log.error("[SR] {}", l); else log.debug("[SR] {}", l); }
            }
        }
        @Override public void flush() {} @Override public void close() {}
    }
}
