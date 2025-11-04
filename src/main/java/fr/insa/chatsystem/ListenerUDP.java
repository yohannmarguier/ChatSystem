package fr.insa.chatsystem;

import javax.swing.*;
import java.io.IOException;
import java.net.*;


public class ListenerUDP{

    private boolean running = false;
    private byte[] buf;
    private int port;
    private DatagramSocket socket;

    /*
    Getter & Setters
     */

    public boolean isRunning() {
        return running;
    }

    public int getPort(){
        return port;
    }

    /*
    Constructors
     */

    public ListenerUDP(int port){
        this.port = port;
    }

    /*
    Methods
     */

    public void start () throws IOException {
        socket = new DatagramSocket(this.port);
        running = true;
        buf = new byte[256];

        while (running) {
            DatagramPacket inPacket  = new DatagramPacket(buf, buf.length);
            socket.receive(inPacket);

            processInPacket(inPacket);
        }
    }

    private void processInPacket(DatagramPacket inPacket) throws IOException{
        String received = new String(inPacket.getData(), 1, inPacket.getLength()-1);
        System.out.println("Received: " + received);

        switch (received) {
            case "init-connection":
                return;
            case "send-message":
                return;
            case "end":
                running = false;
                return;
        }

        sendOutPacket(inPacket.getAddress(), inPacket.getPort());
    }

    // send response to the client
    private void sendOutPacket(InetAddress senderAddress, int senderPort) throws IOException{
        DatagramPacket outPacket = new DatagramPacket(buf, buf.length, senderAddress, senderPort);

        socket.send(outPacket);
    }

}