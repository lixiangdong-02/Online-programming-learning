package com.lunwe.back.controller;


import com.lunwe.back.service.DockerRunner;
import com.lunwe.back.service.ExecutionResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/execute")
public class CodeExecutionController {

    @Autowired
    private DockerRunner dockerRunner;

    @PostMapping("/python")
    public ExecutionResult executePythonCode(@RequestBody CodeRequest request) {
        return dockerRunner.runPythonCode(request.getCode());
    }
}

class CodeRequest {
    private String code;

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
}