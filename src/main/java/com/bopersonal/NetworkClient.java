package com.bopersonal;

import java.io.IOException;
import java.net.Socket;

public class NetworkClient {
    public static Socket connect(String host, int port) throws IOException {
        System.out.println("Connecting to " + host + ":" + port + "...");
        Socket socket = new Socket(host, port);
        System.out.println("Connected to " + socket.getRemoteSocketAddress());
        return socket;
    }
}
