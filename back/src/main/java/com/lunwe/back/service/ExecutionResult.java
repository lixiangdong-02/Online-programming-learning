package com.lunwe.back.service;

public class ExecutionResult {
    private String output;
    private String error;
    private int exitCode;

    public ExecutionResult(String output, String error, int exitCode) {
        this.output = output;
        this.error = error;
        this.exitCode = exitCode;
    }

    // Getters and setters
    public String getOutput() { return output; }
    public String getError() { return error; }
    public int getExitCode() { return exitCode; }
}