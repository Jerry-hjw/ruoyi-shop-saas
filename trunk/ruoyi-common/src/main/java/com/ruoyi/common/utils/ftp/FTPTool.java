package com.ruoyi.common.utils.ftp;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.ArrayUtil;
import cn.hutool.core.util.CharsetUtil;
import cn.hutool.core.util.StrUtil;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.List;

import cn.hutool.extra.ftp.AbstractFtp;
import cn.hutool.extra.ftp.FtpException;
import cn.hutool.extra.ftp.FtpMode;
import org.apache.commons.net.ftp.FTPClient;
import org.apache.commons.net.ftp.FTPFile;
import org.apache.commons.net.ftp.FTPReply;

public class FTPTool extends AbstractFtp {
    public static final int DEFAULT_PORT = 21;
    private FTPClient client;
    private FtpMode mode;
    private boolean backToPwd;
    private int connectTimeout;
    private int dataTimeout;

    public FTPTool(String host) {
        this(host, 21,10000,10000);
    }

    public FTPTool(String host, int port,int connectTimeout,int dataTimeout) {
        this(host, port, "anonymous", "",connectTimeout,dataTimeout);
    }

    public FTPTool(String host, int port, String user, String password,int connectTimeout,int dataTimeout) {
        this(host, port, user, password, CharsetUtil.CHARSET_UTF_8,connectTimeout,dataTimeout);
    }

    public FTPTool(String host, int port, String user, String password, Charset charset,int connectTimeout,int dataTimeout) {
        this(host, port, user, password, charset, (FtpMode)null,connectTimeout,dataTimeout);
    }

    public FTPTool(String host, int port, String user, String password, Charset charset, FtpMode mode,int connectTimeout,int dataTimeout) {
        this.host = host;
        this.port = port;
        this.user = user;
        this.password = password;
        this.charset = charset;
        this.mode = mode;
        this.connectTimeout = connectTimeout;
        this.dataTimeout = dataTimeout;
        this.init();
    }

    public FTPTool init() {
        return this.init(this.host, this.port, this.user, this.password, this.mode,this.connectTimeout,this.dataTimeout);
    }

    public FTPTool init(String host, int port, String user, String password,int connectTimeout,int dataTimeout) {
        return this.init(host, port, user, password, (FtpMode)null,connectTimeout,dataTimeout);
    }

    public FTPTool init(String host, int port, String user, String password, FtpMode mode,int connectTimeout,int dataTimeout) {
        FTPClient client = new FTPClient();
        client.setControlEncoding(this.charset.toString());
        //连接超时
        client.setConnectTimeout(connectTimeout);
        //读取超时
        client.setDataTimeout(dataTimeout);
        try {
            client.connect(host, port);
            client.login(user, password);
//            client.enterLocalPassiveMode();
        } catch (IOException var10) {
            throw new FtpException(var10);
        }

        int replyCode = client.getReplyCode();
        if (!FTPReply.isPositiveCompletion(replyCode)) {
            try {
                client.disconnect();
            } catch (IOException var9) {
            }

            throw new FtpException("Login failed for user [{}], reply code is: [{}]", new Object[]{user, replyCode});
        } else {
            this.client = client;
            if (mode != null) {
                this.setMode(mode);
            }

            return this;
        }
    }

    public FTPTool setMode(FtpMode mode) {
        this.mode = mode;
        switch(mode) {
            case Active:
                this.client.enterLocalActiveMode();
                break;
            case Passive:
                this.client.enterLocalPassiveMode();
        }

        return this;
    }

    public FTPTool setBackToPwd(boolean backToPwd) {
        this.backToPwd = backToPwd;
        return this;
    }

    @Override
    public FTPTool reconnectIfTimeout() {
        String pwd = null;

        try {
            pwd = this.pwd();
        } catch (FtpException var3) {
        }

        return pwd == null ? this.init() : this;
    }

    @Override
    public boolean cd(String directory) {
        if (StrUtil.isBlank(directory)) {
            return false;
        } else {
            try {
                return this.client.changeWorkingDirectory(directory);
            } catch (IOException var3) {
                throw new FtpException(var3);
            }
        }
    }

    @Override
    public String pwd() {
        try {
            return this.client.printWorkingDirectory();
        } catch (IOException var2) {
            throw new FtpException(var2);
        }
    }

    @Override
    public List<String> ls(String path) {
        FTPFile[] ftpFiles = this.lsFiles(path);
        List<String> fileNames = new ArrayList();
        FTPFile[] var4 = ftpFiles;
        int var5 = ftpFiles.length;

        for(int var6 = 0; var6 < var5; ++var6) {
            FTPFile ftpFile = var4[var6];
            fileNames.add(ftpFile.getName());
        }

        return fileNames;
    }

    public FTPFile[] lsFiles(String path) {
        String pwd = null;
        if (StrUtil.isNotBlank(path)) {
            pwd = this.pwd();
            this.cd(path);
        }

        FTPFile[] ftpFiles;
        try {
            ftpFiles = this.client.listFiles();
        } catch (IOException var8) {
            throw new FtpException(var8);
        } finally {
            this.cd(pwd);
        }

        return ftpFiles;
    }

    @Override
    public boolean mkdir(String dir) {
        try {
            return this.client.makeDirectory(dir);
        } catch (IOException var3) {
            throw new FtpException(var3);
        }
    }

    public boolean existFile(String path) {
        FTPFile[] ftpFileArr;
        try {
            ftpFileArr = this.client.listFiles(path);
        } catch (IOException var4) {
            throw new FtpException(var4);
        }

        return ArrayUtil.isNotEmpty(ftpFileArr);
    }

    @Override
    public boolean delFile(String path) {
        String pwd = this.pwd();
        String fileName = FileUtil.getName(path);
        String dir = StrUtil.removeSuffix(path, fileName);
        this.cd(dir);

        boolean isSuccess;
        try {
            isSuccess = this.client.deleteFile(fileName);
        } catch (IOException var10) {
            throw new FtpException(var10);
        } finally {
            this.cd(pwd);
        }

        return isSuccess;
    }

    @Override
    public boolean delDir(String dirPath) {
        FTPFile[] dirs;
        try {
            dirs = this.client.listFiles(dirPath);
        } catch (IOException var10) {
            throw new FtpException(var10);
        }

        FTPFile[] var5 = dirs;
        int var6 = dirs.length;

        for(int var7 = 0; var7 < var6; ++var7) {
            FTPFile ftpFile = var5[var7];
            String name = ftpFile.getName();
            String childPath = StrUtil.format("{}/{}", new Object[]{dirPath, name});
            if (ftpFile.isDirectory()) {
                if (!name.equals(".") && !name.equals("..")) {
                    this.delDir(childPath);
                }
            } else {
                this.delFile(childPath);
            }
        }

        try {
            return this.client.removeDirectory(dirPath);
        } catch (IOException var9) {
            throw new FtpException(var9);
        }
    }

    @Override
    public boolean upload(String destPath, File file) {
        Assert.notNull(file, "file to upload is null !", new Object[0]);
        return this.upload(destPath, file.getName(), file);
    }

    public boolean upload(String path, String fileName, File file) {
        try {
            InputStream in = FileUtil.getInputStream(file);
            Throwable var5 = null;

            boolean var6;
            try {
                var6 = this.upload(path, fileName, (InputStream)in);
            } catch (Throwable var16) {
                var5 = var16;
                throw var16;
            } finally {
                if (in != null) {
                    if (var5 != null) {
                        try {
                            in.close();
                        } catch (Throwable var15) {
                            var5.addSuppressed(var15);
                        }
                    } else {
                        in.close();
                    }
                }

            }

            return var6;
        } catch (IOException var18) {
            throw new FtpException(var18);
        }
    }

    public boolean upload(String path, String fileName, InputStream fileStream) {
        try {
            this.client.setFileType(2);
        } catch (IOException var11) {
            throw new FtpException(var11);
        }

        String pwd = null;
        if (this.backToPwd) {
            pwd = this.pwd();
        }

        boolean isOk;
        if (StrUtil.isNotBlank(path)) {
            this.mkDirs(path);
            isOk = this.cd(path);
            if (!isOk) {
                return false;
            }
        }

        try {
            isOk = this.client.storeFile(fileName, fileStream);
        } catch (IOException var10) {
            throw new FtpException(var10);
        } finally {
            if (this.backToPwd) {
                this.cd(pwd);
            }

        }

        return isOk;
    }

    @Override
    public void download(String path, File outFile) {
        String fileName = FileUtil.getName(path);
        String dir = StrUtil.removeSuffix(path, fileName);
        this.download(dir, fileName, outFile);
    }

    public void download(String path, String fileName, File outFile) {
        if (outFile.isDirectory()) {
            outFile = new File(outFile, fileName);
        }

        if (!outFile.exists()) {
            FileUtil.touch(outFile);
        }

        try {
            OutputStream out = FileUtil.getOutputStream(outFile);
            Throwable var5 = null;

            try {
                this.download(path, fileName, (OutputStream)out);
            } catch (Throwable var15) {
                var5 = var15;
                throw var15;
            } finally {
                if (out != null) {
                    if (var5 != null) {
                        try {
                            out.close();
                        } catch (Throwable var14) {
                            var5.addSuppressed(var14);
                        }
                    } else {
                        out.close();
                    }
                }

            }

        } catch (IOException var17) {
            throw new FtpException(var17);
        }
    }

    public void download(String path, String fileName, OutputStream out) {
        String pwd = null;
        if (this.backToPwd) {
            pwd = this.pwd();
        }

        this.cd(path);

        try {
//            this.client.enterLocalPassiveMode();
            this.client.setFileType(2);
            this.client.retrieveFile(fileName, out);
        } catch (IOException var9) {
            throw new FtpException(var9);
        } finally {
            if (this.backToPwd) {
                this.cd(pwd);
            }

        }

    }

    public FTPClient getClient() {
        return this.client;
    }

    @Override
    public void close() throws IOException {
        if (null != this.client) {
            this.client.logout();
            if (this.client.isConnected()) {
                this.client.disconnect();
            }

            this.client = null;
        }

    }
}

