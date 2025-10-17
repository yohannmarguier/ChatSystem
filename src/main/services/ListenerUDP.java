package main.services;

import javax.imageio.IIOException;
import java.io.IOException;
import java.net.*;


public class ListenerUDP{

    private boolean running;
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

    public void startListening () throws IOException {
        socket = new DatagramSocket(4445);
        running = true;
        buf = new byte[256];

        while (running) {
            DatagramPacket inPacket  = new DatagramPacket(buf, buf.length);
            socket.receive(inPacket);

            processInPacket(inPacket);
        }
    }

    public void processInPacket(DatagramPacket inPacket) throws IOException{
        String received = new String(inPacket.getData(), 0, inPacket.getLength());
        System.out.println("Received: " + received);

        if (received.equals("end")) {
            running = false;
            return;
        }

        sendOutPacket(inPacket.getAddress(), inPacket.getPort());
    }

    // send response to the client
    public void sendOutPacket(InetAddress senderAddress, int senderPort) throws IOException{
        DatagramPacket outPacket = new DatagramPacket(buf, buf.length, senderAddress, senderPort);
        socket.send(outPacket);
    }


}