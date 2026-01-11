package com.tcb.hw.controler;

import com.sun.net.httpserver.HttpExchange;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tcb.hw.exeption.RecordNotFoundException;
import com.tcb.hw.model.PoolInsert;
import com.tcb.hw.model.PoolQuantile;
import com.tcb.hw.model.QuantileResponse;
import com.tcb.hw.model.Response;
import com.tcb.hw.service.PoolService;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;

public class PoolHandler {

    private final ObjectMapper mapper;
    private final PoolService poolService;

    public PoolHandler(){
        mapper = new ObjectMapper();
        poolService = new PoolService();
    }

    public void handlePool(HttpExchange exchange) {
        try {
            InputStream requestBody = exchange.getRequestBody();
            PoolInsert pool = mapper.readValue(requestBody, PoolInsert.class);

            String result = poolService.insert(pool);

            Response res = new Response(200, result, new ArrayList<>());
            buildResponse(exchange, res, 200);
        } catch (Exception e){
            e.printStackTrace();
            Response res = new Response(500, e.getMessage(), new ArrayList<>());
            buildResponse(exchange, res, 500);
        }

    }

    public void handleQuantile(HttpExchange exchange) {
        try {
            InputStream requestBody = exchange.getRequestBody();
            PoolQuantile poolQuantile = mapper.readValue(requestBody, PoolQuantile.class);

            QuantileResponse result = poolService.quantile(poolQuantile);

            Response res = new Response(200, "success", result);
            buildResponse(exchange, res, 200);
        } catch (RecordNotFoundException e){
            e.printStackTrace();
            Response res = new Response(404, e.getMessage(), new ArrayList<>());
            buildResponse(exchange, res, 404);
        } catch ( Exception e){
            e.printStackTrace();
            Response res = new Response(500, e.getMessage(), new ArrayList<>());
            buildResponse(exchange, res, 500);
        }
    }


    private void buildResponse(HttpExchange exchange, Object response, int code)  {
        try {
            String json = mapper.writeValueAsString(response);
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(code, bytes.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(bytes);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}