package com.tcb.hw;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import com.tcb.hw.controler.PoolHandler;


public class Main {

    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);

        PoolHandler poolHandler = new PoolHandler();
        server.createContext("/pool", poolHandler::handlePool);
        server.createContext("/quantile", poolHandler::handleQuantile);

        server.start();
        System.out.println("Server is running on http://localhost:8080");
    }

}