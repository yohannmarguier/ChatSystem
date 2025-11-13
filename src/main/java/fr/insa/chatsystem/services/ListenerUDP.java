package fr.insa.chatsystem.services;

import java.io.IOException;
import java.net.*;


public class ListenerUDP{

    private boolean running = false;
    private byte[] buf;
    private int port;
    private DatagramSocket socket;

    /*
     * Constructors
     */

    public ListenerUDP(int port){
        this.port = port;
    }

    /*
     * Getters & Setters
     */

    public boolean isRunning() {
        return running;
    }

    public int getPort(){
        return port;
    }

    /*
     * Methods
     */

    // Démarer l'écoute
    public void start () throws IOException {
        socket = new DatagramSocket(this.port);
        running = true;
        buf = new byte[256];
        System.out.println("ListenerUDP started on port " + port + "\n");
    }

    public void stop(){
        if (socket != null && !socket.isClosed()) {
            socket.close();
        }
        running = false;
    }

    public DatagramPacket receive() throws IOException {
        buf = new byte[256];
        DatagramPacket inPacket  = new DatagramPacket(buf, buf.length);
        socket.receive(inPacket);
        return inPacket;
    }

    /**
     *
     * @param timout is the time out in ms
     * @return the DatagramPacket filled by received data
     * @throws IOException if socket.receive() fails
     * @throws SocketTimeoutException if time out expires
     */
    public DatagramPacket receiveTimeOut(int timout) throws IOException, SocketTimeoutException {
        socket.setSoTimeout(timout);
        return this.receive();
    }

    public void resetTimeOut(){
        try {
            socket.setSoTimeout(0);
        }catch (Exception e){
            e.printStackTrace();
        }

    }

    public void async_receive(){

    }
}