package com.iot;

import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.io.OutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.net.InetSocketAddress;

public class SimpleHttpServer {
    private static final int PORT = 8080;
    private static SimulatorService simulator;

    public static void main(String[] args) throws IOException {

        simulator = new SimulatorService();
        new Thread(simulator).start();

        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);

        server.createContext("/api/data", new DataHandler());

        server.createContext("/", new StaticFileHandler());

        server.setExecutor(null);
        System.out.println("Server started on port " + PORT);
        System.out.println("Open http://localhost:" + PORT + " in your browser.");
        server.start();
    }

    static class DataHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {

            exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
            exchange.getResponseHeaders().set("Content-Type", "application/json");

            if ("GET".equals(exchange.getRequestMethod())) {
                HealthData data = simulator.getCurrentData();
                String jsonResponse = data != null ? data.toSafeJson() : "{}";

                exchange.sendResponseHeaders(200, jsonResponse.length());
                OutputStream os = exchange.getResponseBody();
                os.write(jsonResponse.getBytes());
                os.close();
            } else {
                exchange.sendResponseHeaders(405, -1); // Method Not Allowed
            }
        }
    }

    static class StaticFileHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String root = "src";
            String uri = exchange.getRequestURI().getPath();

            if (uri.equals("/")) {
                uri = "/index.html";
            }

            File file = new File(root + uri).getCanonicalFile();

            if (!file.getPath().startsWith(new File(root).getCanonicalPath())) {
                exchange.sendResponseHeaders(403, -1);
                return;
            }

            if (file.isDirectory()) {
                exchange.sendResponseHeaders(403, -1);
                return;
            }

            if (!file.exists()) {
                exchange.sendResponseHeaders(404, -1);
                System.out.println("File not found: " + file.getPath());
                return;
            }

            String mimeType = "text/plain";
            if (uri.endsWith(".html"))
                mimeType = "text/html";
            else if (uri.endsWith(".css"))
                mimeType = "text/css";
            else if (uri.endsWith(".js"))
                mimeType = "application/javascript";

            exchange.getResponseHeaders().set("Content-Type", mimeType);
            exchange.sendResponseHeaders(200, file.length());

            OutputStream os = exchange.getResponseBody();
            FileInputStream fs = new FileInputStream(file);
            final byte[] buffer = new byte[0x10000];
            int count = 0;
            while ((count = fs.read(buffer)) >= 0) {
                os.write(buffer, 0, count);
            }
            fs.close();
            os.close();
        }
    }
}
