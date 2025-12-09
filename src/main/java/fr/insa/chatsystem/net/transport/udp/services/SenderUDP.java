package fr.insa.chatsystem.net.transport.udp.services;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.SocketException;

/**
 * Manages the sending of message with UDP.
 */
public class SenderUDP{

    /** socket is the DatagramSocket of the SenderUDP. */
    private DatagramSocket socket;
    /** isOpened indicates if the senderUDP is open */
    private boolean isOpened = false;

    /* -----------------------------------Constructors---------------------------------------------- */

    /**
     * Instantiates a new SenderUDP by passing a port.
     *
     * @param port is the port on which the server will send.
     * @throws SocketException if the port is invalid.
     */
    public SenderUDP(int port) throws SocketException{
        this.socket = new DatagramSocket(port);
    }

    /**
     * Instantiates a new SenderUDP by passing a IOContext.
     *
     * @param socket is the DatagramSocket on which the SenderUDP can send message.
     */
    public SenderUDP(DatagramSocket socket){
        this.socket = socket;
    }

    /*--------------------------------Getters&Setters--------------------------------------------*/

    /**
     * Returns the port of the SenderUDP.
     *
     * @return the port of socket.
     */
    public int getPort(){
        return socket.getPort();
    }

    /**
     * Return is the server is opened.
     *
     * @return true if the sender is opened else false.
     */
    public boolean isOpened(){
        return isOpened;
    }

    /*---------------------------------- Methods-----------------------------------------------*/

    /**
     * Opens the SenderUDP.
     *
     * @throws IOException if socket initialisation fails.
     */
    public void open() throws IOException{
        if(!isOpened && this.socket == null){
            socket = new DatagramSocket();
        }
        this.isOpened = true;
    }

    /**
     * Closes the SenderUDP by closing the socket.
     */
    public void close() {
        if (socket != null && !socket.isClosed()) {
            socket.close();
        }
        this.isOpened = false;
    }

    /**
     * Sends a message the targetPort at the targetAddress.
     *
     * @param message is the string of the message.
     * @param targetAddress is the address of the recipient.
     * @param targetPort is the port of the receiving service.
     * @throws IOException if an I/O error occurs, or the socket is closed
     */
    public void sendMessage(String message, InetAddress targetAddress, int targetPort) throws IOException {
        if(isOpened){
            byte[] buffer = message.getBytes();
            DatagramPacket packet = new DatagramPacket(buffer, buffer.length, targetAddress, targetPort);
            socket.send(packet);
        }else {
            System.out.println("[SenderUDP] Error: Socket is closed");
        }
    }

    /**
     * Broadcasts the message on the port.
     *
     * @param message is the string of the message.
     * @param targetPort is port of the receiving service.
     * @throws IOException if a I/O error occurs, or the socket is closed.
     */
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

