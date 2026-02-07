package com.bopersonal;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;

public class NetworkLoopbackTest {
    public static void main(String[] args) throws Exception {
        final int port = 55000;

        Thread serverThread = new Thread(() -> {
            try (ServerSocket ss = new ServerSocket(port)) {
                System.out.println("[Server] Listening on port " + port);
                try (Socket s = ss.accept()) {
                    System.out.println("[Server] Accepted connection from " + s.getRemoteSocketAddress());
                    BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()));
                    PrintWriter out = new PrintWriter(new OutputStreamWriter(s.getOutputStream()), true);
                    String line = in.readLine();
                    System.out.println("[Server] Received: " + line);
                    out.println("PONG:" + line);
                    System.out.println("[Server] Sent response and closing");
                }
            } catch (Exception e) {
                System.out.println("[Server] Error: " + e.getMessage());
            }
        });

        serverThread.start();

        // Give server a moment to start
        Thread.sleep(200);

        // Client side
        try (Socket client = new Socket("localhost", port)) {
            System.out.println("[Client] Connected to server");
            BufferedReader in = new BufferedReader(new InputStreamReader(client.getInputStream()));
            PrintWriter out = new PrintWriter(new OutputStreamWriter(client.getOutputStream()), true);
            out.println("PING_TEST");
            String resp = in.readLine();
            System.out.println("[Client] Received: " + resp);
        } catch (Exception e) {
            System.out.println("[Client] Error: " + e.getMessage());
        }

        serverThread.join();
        System.out.println("Loopback test completed.");
    }
}
