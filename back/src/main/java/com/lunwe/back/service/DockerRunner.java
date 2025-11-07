
package com.lunwe.back.service;
import org.springframework.stereotype.Service;
import java.io.*;
import java.nio.file.*;
import java.util.concurrent.*;

@Service
public class DockerRunner {

    private final ExecutorService executor = Executors.newCachedThreadPool();
//Python配置
    public ExecutionResult runPythonCode(String code) {
        final String DOCKER_IMAGE = "python:3.14-rc-slim";
        try {
            // 创建临时目录和文件
            Path tempDir = Files.createTempDirectory("code-run");
            Path codeFile = tempDir.resolve("main.py");
            Files.writeString(codeFile, code);

            // 构建Docker命令
            String[] cmd = {
                    "docker-compose", "-f", "F:\\Develop\\project\\back\\src\\main\\resources\\DockerCompose.yml",
                    "run", "--rm",
                    "-v", tempDir.toAbsolutePath().toString().replace("\\", "/") + ":/app:ro",
                    "python-executor",
                    "python", "/app/main.py"
            };
//            System.out.println("临时目录路径: " + tempDir.toAbsolutePath());
//            System.out.println("代码文件内容: " + Files.readString(codeFile));

            // 执行命令并设置超时
            Process process = Runtime.getRuntime().exec(cmd);

            // 异步读取输出和错误流
            Future<String> outputFuture = executor.submit(() ->
                    readStream(process.getInputStream()));
            Future<String> errorFuture = executor.submit(() ->
                    readStream(process.getErrorStream()));

            // 等待进程结束（最多6秒）
            boolean completed = process.waitFor(6, TimeUnit.SECONDS);

            // 处理结果
            String output = outputFuture.get();
            String error = errorFuture.get();
            int exitCode = completed ? process.exitValue() : -1;

            // 清理临时目录
            FileUtils.deleteDirectory(tempDir.toFile());

            return new ExecutionResult(output, error, exitCode);
        } catch (Exception e) {
            return new ExecutionResult("", "Execution failed: " + e.getMessage(), -1);
        }

    }



    public ExecutionResult runJavaCode(String code) {
        final String DOCKER_IMAGE = "eclipse-temurin";
        try {
            // 创建临时目录和文件
            Path tempDir = Files.createTempDirectory("code-run");
            Path codeFile = tempDir.resolve("Main.java");
            Files.writeString(codeFile, code);

            // 构建Docker命令
            String[] cmd = {
                    "docker-compose", "-f", "F:\\Develop\\project\\back\\src\\main\\resources\\DockerCompose.yml",
                    "run", "--rm",
                    "-v", tempDir.toAbsolutePath().toString().replace("\\", "/") + ":/app:ro",
                    "java-executor",  // 使用 compose 中定义的服务名
                    "java", "/app/Main.java"
            };
            // 执行命令并设置超时
            Process process = Runtime.getRuntime().exec(cmd);

            // 异步读取输出和错误流
            Future<String> outputFuture = executor.submit(() ->
                    readStream(process.getInputStream()));
            Future<String> errorFuture = executor.submit(() ->
                    readStream(process.getErrorStream()));

            // 等待进程结束（最多6秒）
            boolean completed = process.waitFor(6, TimeUnit.SECONDS);

            // 处理结果
            String output = outputFuture.get();
            String error = errorFuture.get();
            int exitCode = completed ? process.exitValue() : -1;

            // 清理临时目录
            FileUtils.deleteDirectory(tempDir.toFile());

            return new ExecutionResult(output, error, exitCode);
        } catch (Exception e) {
            return new ExecutionResult("", "Execution failed: " + e.getMessage(), -1);
        }
    }

    public ExecutionResult runMysqlCode(String code) {
        final String DOCKER_IMAGE = "mysql:8.0";
        Path tempDir = null;
        try {
            // 1. 创建临时目录和文件
            tempDir = Files.createTempDirectory("mysql-run");
            Path codeFile = tempDir.resolve("script.sql");
            Files.writeString(codeFile, code);

            // 2. 构建Docker命令（添加认证和正确执行方式）
            String[] cmd = {
                    "docker", "run", "--rm",
                    "-v", tempDir.toString() + ":/app:ro",
                    "-v", "mysql_data:/var/lib/mysql",  // 添加数据卷挂载
                    "-e", "MYSQL_ROOT_PASSWORD=123456",
                    "mysql:8.0",
                    "sh", "-c",
                    "mkdir -p /var/run/mysqld && " +
                            "chown mysql:mysql /var/run/mysqld && " +
                            "mkdir -p /var/lib/mysql && " +  // 确保数据目录存在
                            "chown mysql:mysql /var/lib/mysql && " +  // 设置权限
                            "mysqld --user=mysql --initialize-insecure && " +  // 初始化数据目录
                            "mysqld --user=mysql & " +  // 启动服务
                            "while ! mysqladmin ping -uroot -p123456 --silent; do sleep 1; done && " +
                            "mysql -uroot -p123456 -e 'source /app/script.sql'"
            };

            // 3. 执行命令
            Process process = Runtime.getRuntime().exec(cmd);

            // 4. 异步读取输出/错误流（略，保持你的原有逻辑）
            Future<String> outputFuture = executor.submit(() -> readStream(process.getInputStream()));
            Future<String> errorFuture = executor.submit(() -> readStream(process.getErrorStream()));

            // 5. 设置更长的超时（如30秒）
            boolean completed = process.waitFor(30, TimeUnit.SECONDS);

            // 6. 获取结果
            String output = outputFuture.get();
            String error = errorFuture.get();
            int exitCode = completed ? process.exitValue() : -1;

            return new ExecutionResult(output, error, exitCode);
        } catch (Exception e) {
            return new ExecutionResult("", "Execution failed: " + e.getMessage(), -1);
        } finally {
            // 7. 确保清理临时目录
            if (tempDir != null) {
                try {
                    FileUtils.deleteDirectory(tempDir.toFile());
                } catch (IOException e) {
                    System.err.println("Failed to clean temp dir: " + e.getMessage());
                }
            }
        }
    }

    public ExecutionResult runCCode(String code) {
        final String DOCKER_IMAGE = "dfb32f0fd361";
        try {
            // 创建临时目录和文件
            Path tempDir = Files.createTempDirectory("code-run");
            Path codeFile = tempDir.resolve("main.cpp");
            Files.writeString(codeFile, code);

            // 构建Docker命令
            String[] cmd = {
                    "docker-compose", "-f", "F:\\Develop\\project\\back\\src\\main\\resources\\DockerCompose.yml",
                    "run", "--rm",
                    "-v", tempDir.toAbsolutePath().toString().replace("\\", "/") + ":/app:ro",
                    "gcc-builder",
                    "sh", "-c",
                    "mkdir -p /app/build && " +  // 创建专用构建目录
                            "g++ /app/main.cpp -o /app/build/output && " +  // 输出到子目录
                            "/app/build/output"  // 运行编译后的程序
            };
            // 执行命令并设置超时
            Process process = Runtime.getRuntime().exec(cmd);

            // 异步读取输出和错误流
            Future<String> outputFuture = executor.submit(() ->
                    readStream(process.getInputStream()));
            Future<String> errorFuture = executor.submit(() ->
                    readStream(process.getErrorStream()));

            // 等待进程结束（最多6秒）
            boolean completed = process.waitFor(6, TimeUnit.SECONDS);

            // 处理结果
            String output = outputFuture.get();
            String error = errorFuture.get();
            int exitCode = completed ? process.exitValue() : -1;

            // 清理临时目录
            FileUtils.deleteDirectory(tempDir.toFile());

            return new ExecutionResult(output, error, exitCode);
        } catch (Exception e) {
            return new ExecutionResult("", "Execution failed: " + e.getMessage(), -1);
        }
    }


    public ExecutionResult runGOCode(String code) {
        final String DOCKER_SERVICE = "go-executor"; // 对应 docker-compose 中的 Go 服务名
        try {
            // 创建临时目录和 Go 源文件
            Path tempDir = Files.createTempDirectory("go-code-run");
            Path codeFile = tempDir.resolve("main.go"); // Go 程序通常以 main.go 作为入口
            Files.writeString(codeFile, code);

            // 构建 Docker 命令：运行 go-executor 服务，编译并执行代码
            String[] cmd = {
                    "docker-compose", "-f", "F:\\Develop\\project\\back\\src\\main\\resources\\DockerCompose.yml",
                    "run", "--rm", // --rm 表示运行后自动删除容器
                    "-v", tempDir.toAbsolutePath().toString().replace("\\", "/") + ":/app:rw", // 只读挂载临时目录
                    DOCKER_SERVICE,
                    "sh", "-c",
                    // Go 编译命令：-o 指定输出到 build 目录的 output 可执行文件，然后运行
                    "mkdir -p /app/build && " +
                            "go build -o /app/build/output /app/main.go && " +
                            "/app/build/output"
            };

            // 执行命令并设置超时
            Process process = Runtime.getRuntime().exec(cmd);

            // 异步读取输出和错误流（复用已有的 executor 和 readStream 方法）
            Future<String> outputFuture = executor.submit(() ->
                    readStream(process.getInputStream()));
            Future<String> errorFuture = executor.submit(() ->
                    readStream(process.getErrorStream()));

            // 等待进程结束（最多6秒，可根据需要调整）
            boolean completed = process.waitFor(6, TimeUnit.SECONDS);

            // 获取执行结果
            String output = outputFuture.get();
            String error = errorFuture.get();
            int exitCode = completed ? process.exitValue() : -1;

            // 清理临时目录
            FileUtils.deleteDirectory(tempDir.toFile());

            return new ExecutionResult(output, error, exitCode);
        } catch (Exception e) {
            return new ExecutionResult("", "Execution failed: " + e.getMessage(), -1);
        }
    }

    public ExecutionResult runCpulsCode(String code) {
        final String DOCKER_IMAGE = "dfb32f0fd361";
        try {
            // 创建临时目录和文件
            Path tempDir = Files.createTempDirectory("code-run");
            Path codeFile = tempDir.resolve("cplus.cpp");
            Files.writeString(codeFile, code);

            // 构建Docker命令
            String[] cmd = {
                    "docker-compose", "-f", "F:\\Develop\\project\\back\\src\\main\\resources\\DockerCompose.yml",
                    "run", "--rm",
                    "-v", tempDir.toAbsolutePath().toString().replace("\\", "/") + ":/app:ro",
                    "gcc-builder",
                    "sh", "-c",
                    "mkdir -p /app/build && " +  // 创建专用构建目录
                            "g++ /app/cplus.cpp -o /app/build/output && " +  // 输出到子目录
                            "/app/build/output"  // 运行编译后的程序
            };
            // 执行命令并设置超时
            Process process = Runtime.getRuntime().exec(cmd);

            // 异步读取输出和错误流
            Future<String> outputFuture = executor.submit(() ->
                    readStream(process.getInputStream()));
            Future<String> errorFuture = executor.submit(() ->
                    readStream(process.getErrorStream()));

            // 等待进程结束（最多6秒）
            boolean completed = process.waitFor(6, TimeUnit.SECONDS);

            // 处理结果
            String output = outputFuture.get();
            String error = errorFuture.get();
            int exitCode = completed ? process.exitValue() : -1;

            // 清理临时目录
            FileUtils.deleteDirectory(tempDir.toFile());

            return new ExecutionResult(output, error, exitCode);
        } catch (Exception e) {
            return new ExecutionResult("", "Execution failed: " + e.getMessage(), -1);
        }
    }

    private String readStream(InputStream inputStream) throws IOException {
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(inputStream))) {
            StringBuilder output = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                output.append(line).append("\n");
            }
            return output.toString();
        }
    }

    // 内部工具类用于删除目录
    private static class FileUtils {
        static void deleteDirectory(File file) throws IOException {
            if (file.isDirectory()) {
                for (File sub : file.listFiles()) {
                    deleteDirectory(sub);
                }
            }
            Files.delete(file.toPath());
        }
    }
}