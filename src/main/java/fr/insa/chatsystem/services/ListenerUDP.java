package fr.insa.chatsystem.services;

import java.io.IOException;
import java.net.*;


public class ListenerUDP{

    private boolean listening = false;
    private byte[] buf;
    private DatagramSocket socket;

    /*
     * Constructors
     */

    public ListenerUDP(DatagramSocket socket){
        this.socket = socket;
    }

    /*
     * Getters & Setters
     */

    public boolean isListening() {
        return listening;
    }

    public int getPort(){
        return socket.getPort();
    }

    /*
     * Methods
     */

    // Démarer l'écoute
    public void start() throws IOException{
        if(socket == null){
            throw new IOException("Socket is null");
        }
        this.listening = true;
        buf = new byte[256];
    }

    public void stop(){
        if (socket != null && !socket.isClosed()) {
            socket.close();
        }
        this.listening = false;
    }

    public DatagramPacket receive() throws IOException {
        if(isListening()){
            buf = new byte[256];
            DatagramPacket inPacket  = new DatagramPacket(buf, buf.length);
            socket.receive(inPacket);
            return inPacket;
        }else{
            System.out.println("[ReceiverUDP] Error: Socket is closed");
            throw new IOException("Socket is closed");
        }
    }

    public DatagramPacket receive(InetAddress pIgnoredAddress) throws IOException {
        if(isListening()){
            DatagramPacket inPacket  = receive();
            if(!inPacket.getAddress().equals(pIgnoredAddress)){
                return inPacket;
            }else{
                return null;
            }
        }else{
            System.out.println("[ReceiverUDP] Error: Socket is closed");
            throw new IOException("Socket is closed");
        }
    }

    /**Returns a DatagramPack for the port if it has been received within TIMEOUT. It automatically reset
     * the TIMEOUT
     *
     * @param timout is the time out in ms
     * @return the DatagramPacket filled by received data
     * @throws IOException if socket.receive() fails
     * @throws SocketTimeoutException if time out expires, It
     */
    public DatagramPacket receiveTimeOut(int timout) throws IOException {
        socket.setSoTimeout(timout);
        try{
            DatagramPacket packet = this.receive();
            resetTimeOut();
            return packet;
        }catch(IOException e){
            resetTimeOut();
            throw e;
        }
    }

    public DatagramPacket receiveTimeOut(int timout, InetAddress pIgnoredAddress) throws IOException{
        socket.setSoTimeout(timout);
        try{
            DatagramPacket packet = this.receive(pIgnoredAddress);
            resetTimeOut();
            return packet;
        }catch(IOException e){
            resetTimeOut();
            throw e;
        }
    }

    public void resetTimeOut(){
        try {
        socket.setSoTimeout(0);
        }catch (Exception e){
            e.printStackTrace();
        }
    }

    public DatagramSocket getSocket(){
        return this.socket;
    }
}