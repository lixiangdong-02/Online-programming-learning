package com.lunwe.back.controller;


import com.lunwe.back.service.DockerRunner;
import com.lunwe.back.service.ExecutionResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/execute")
public class CodeExecutionController {

    @Autowired
    private DockerRunner dockerRunner;

    @PostMapping("/python")//书写python
    public ExecutionResult executePythonCode(@RequestBody CodeRequest request) {
        return dockerRunner.runPythonCode(request.getCode());
    }
    @PostMapping("/java")
    public ExecutionResult executionJavaResult(@RequestBody CodeRequest request){
        return dockerRunner.runJavaCode(request.getCode());
    }
    @PostMapping("/mysql")
    public ExecutionResult executionMysqlResult(@RequestBody CodeRequest request){
        return dockerRunner.runMysqlCode(request.getCode());
    }
    @PostMapping("/c")
    public ExecutionResult executionCResult(@RequestBody CodeRequest request){
        return dockerRunner.runCCode(request.getCode());
    }
    @PostMapping("/go")
    public ExecutionResult executionGOResult(@RequestBody CodeRequest request){
        return dockerRunner.runGOCode(request.getCode());
    }
    @PostMapping("/cplus")
    public ExecutionResult executionCplusResult(@RequestBody CodeRequest request){
        return  dockerRunner.runCpulsCode(request.getCode());
    }




}

