package fr.insa.chatsystem;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.SocketException;

public class SenderUDP {

    private DatagramSocket socket;
    private InetAddress address;
    private int port;

    /*
     * Constructors
     */

    public SenderUDP() {}

    public SenderUDP(int port) throws IOException {
        this.port = port;
        this.socket = new DatagramSocket();
    }

    public SenderUDP(InetAddress address, int port) throws IOException {
        this.port = port;
        this.address = address;
        this.socket = new DatagramSocket();
    }

    /*
     * Methods
     */

    public void sendMessage(String message, InetAddress targetAddress, int targetPort) throws IOException {
        byte[] buffer = message.getBytes();
        DatagramPacket packet = new DatagramPacket(buffer, buffer.length, targetAddress, targetPort);
        socket.send(packet);
    }

    public void BroadcastMessage(String message) throws IOException {
        socket.setBroadcast(true);
        byte[] buffer = message.getBytes();
        InetAddress broadcastAddress = InetAddress.getByName("255.255.255.255");
        DatagramPacket packet = new DatagramPacket(buffer, buffer.length, broadcastAddress, port);
        socket.send(packet);
    }

    public void close() {
        if (socket != null && !socket.isClosed()) {
            socket.close();
        }
    }

    /*
     * Getters & Setters
     */

}

