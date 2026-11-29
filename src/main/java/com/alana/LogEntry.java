package com.alana;

import java.time.LocalDateTime;

public class LogEntry {
    private String ip;
    private LocalDateTime time;
    private String method;
    private String endpoint;
    private int statusCode;

    public LogEntry(String ip, LocalDateTime time, String method, String endpoint, int statusCode) {
        this.ip = ip;
        this.time = time;
        this.method = method;
        this.endpoint = endpoint;
        this.statusCode = statusCode;
    }

    public String getIp() {
        return ip;
    }

    public LocalDateTime getTime() {
        return time;
    }

    public String getMethod() {
        return method;
    }

    public String getEndpoint() {
        return endpoint;
    }

    public int getStatusCode() {
        return statusCode;
    }
}
