package fr.insa.chatsystem.services;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;

public class SenderUDP {

    private DatagramSocket socket;
    private InetAddress address;

    /* -----------------------------------Constructors---------------------------------------------- */

    public SenderUDP(){
    }

    public SenderUDP(InetAddress address){
        this.address = address;
    }

    /*---------------------------------- Methods-----------------------------------------------*/

    public void sendMessage(String message, InetAddress targetAddress, int targetPort) throws IOException {
        byte[] buffer = message.getBytes();
        DatagramPacket packet = new DatagramPacket(buffer, buffer.length, targetAddress, targetPort);
        socket.send(packet);
    }

    public void BroadcastMessage(String message, int targetPort) throws IOException {
        socket.setBroadcast(true);
        byte[] buffer = message.getBytes();
        InetAddress broadcastAddress = InetAddress.getByName("255.255.255.255");
        DatagramPacket packet = new DatagramPacket(buffer, buffer.length, broadcastAddress, targetPort);
        socket.send(packet);
    }

    public void open() throws IOException{
        this.socket = new DatagramSocket();
    }

    public void close() {
        if (socket != null && !socket.isClosed()) {
            socket.close();
        }
    }

}

