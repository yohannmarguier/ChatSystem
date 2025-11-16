package fr.insa.chatsystem.services;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.SocketException;

public class SenderUDP{

    private DatagramSocket socket;
    private boolean isOpened = false;

    /* -----------------------------------Constructors---------------------------------------------- */

    public SenderUDP() throws SocketException{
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

    public boolean isOpened(){
        return isOpened;
    }

    /*---------------------------------- Methods-----------------------------------------------*/

    public void open() throws IOException{
        if(!isOpened && this.socket == null){
            socket = new DatagramSocket();
        }
        this.isOpened = true;
    }

    public void close() {
        if (socket != null && !socket.isClosed()) {
            socket.close();
        }
        this.isOpened = false;
    }

    public void sendMessage(String message, InetAddress targetAddress, int targetPort) throws IOException {
        if(isOpened){
            byte[] buffer = message.getBytes();
            DatagramPacket packet = new DatagramPacket(buffer, buffer.length, targetAddress, targetPort);
            socket.send(packet);
        }else {
            System.out.println("[SenderUDP] Error: Socket is closed");
        }
    }

    public void BroadcastMessage(String message, int targetPort) throws IOException {
        if(isOpened){
            socket.setBroadcast(true);
            byte[] buffer = message.getBytes();

            InetAddress broadcastAddress = InetAddress.getByName("255.255.255.255");
            DatagramPacket packet = new DatagramPacket(buffer, buffer.length, broadcastAddress, targetPort);
            socket.send(packet);
        }else{
            System.out.println("[SenderUDP] Error: Socket is closed");
        }
    }

}

