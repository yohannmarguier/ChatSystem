package fr.insa.chatsystem.services;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.SocketException;

public class SenderUDP {

    private DatagramSocket socket;

    /* -----------------------------------Constructors---------------------------------------------- */

    public SenderUDP() throws SocketException{
        this.socket = new DatagramSocket();
    }

    public SenderUDP(int port) throws SocketException{
        this.socket = new DatagramSocket(port);
    }

    public SenderUDP(DatagramSocket socket){
        this.socket = socket;
    }

    /*--------------------------------Getters&Setters--------------------------------------------*/

    public int getPort(){
        return socket.getPort();
    }

    /*---------------------------------- Methods-----------------------------------------------*/

    public void open() throws IOException{
        System.out.println("Sender is opened !");
    }

    public void close() {
        if (socket != null && !socket.isClosed()) {
            socket.close();
        }
    }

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

}

