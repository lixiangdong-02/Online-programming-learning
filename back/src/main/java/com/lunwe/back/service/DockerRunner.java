
package com.lunwe.back.service;
import org.springframework.stereotype.Service;
import java.io.*;
import java.nio.file.*;
import java.util.concurrent.*;

@Service
public class DockerRunner {

    private static final String DOCKER_IMAGE = "code-runner:1.0";
    private final ExecutorService executor = Executors.newCachedThreadPool();

    public ExecutionResult runPythonCode(String code) {
        try {
            // 1. 创建临时目录和文件
            Path tempDir = Files.createTempDirectory("code-run");
            Path codeFile = tempDir.resolve("main.py");
            Files.writeString(codeFile, code);

            // 2. 构建Docker命令
            String[] cmd = {
                    "docker", "run", "--rm",
                    "--memory=100m",         // 内存限制
                    "--cpus=0.5",            // CPU限制
                    "--network=none",        // 禁用网络
                    "--read-only",           // 只读文件系统
                    "-v", tempDir.toString() + ":/app:ro", // 只读挂载
                    DOCKER_IMAGE
            };

            // 3. 执行命令并设置超时
            Process process = Runtime.getRuntime().exec(cmd);

            // 4. 异步读取输出和错误流
            Future<String> outputFuture = executor.submit(() ->
                    readStream(process.getInputStream()));
            Future<String> errorFuture = executor.submit(() ->
                    readStream(process.getErrorStream()));

            // 5. 等待进程结束（最多6秒）
            boolean completed = process.waitFor(6, TimeUnit.SECONDS);

            // 6. 处理结果
            String output = outputFuture.get();
            String error = errorFuture.get();
            int exitCode = completed ? process.exitValue() : -1;

            // 7. 清理临时目录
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