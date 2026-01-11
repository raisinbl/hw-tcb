package com.tcb.hw.model;

import java.util.UUID;

public class Response {

    private final int statusCode;
    private final String requestId;
    private String message;
    private Object data;

    public Response(int statusCode, String message, Object data) {
        this.statusCode = statusCode;
        this.message = message;
        this.data = data;
        requestId = UUID.randomUUID().toString();
    }

    public Response(int statusCode, String message) {
        this.statusCode = statusCode;
        this.message = message;
        requestId = UUID.randomUUID().toString();
    }

    public String getMessage() {
        return message;
    }

    public Object getData() {
        return data;
    }

    public int getStatusCode() {
        return statusCode;
    }

    public String getRequestId() {
        return requestId;
    }
}
