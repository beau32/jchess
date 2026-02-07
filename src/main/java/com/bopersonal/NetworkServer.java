package com.bopersonal;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class NetworkServer {
    private ServerSocket serverSocket;

    public NetworkServer(int port) throws IOException {
        this.serverSocket = new ServerSocket(port);
    }

    public Socket accept() throws IOException {
        System.out.println("Waiting for opponent to connect on port " + serverSocket.getLocalPort() + "...");
        Socket socket = serverSocket.accept();
        System.out.println("Opponent connected from " + socket.getRemoteSocketAddress());
        return socket;
    }

    public void close() throws IOException {
        serverSocket.close();
    }
}
