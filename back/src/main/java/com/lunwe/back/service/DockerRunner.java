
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
                    "--memory=100m",
                    "--cpus=0.5",
                    "--network=none",
//                    "--read-only",
                    "-v", tempDir.toAbsolutePath().toString().replace("\\", "/") + ":/app:ro",
                    DOCKER_IMAGE,  // 使用常量
                    "python", "/app/main.py"
            };
            System.out.println("临时目录路径: " + tempDir.toAbsolutePath());
            System.out.println("代码文件内容: " + Files.readString(codeFile));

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