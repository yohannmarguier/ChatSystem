package fr.insa.chatsystem.net.transport.udp.services;

import fr.insa.chatsystem.net.transport.udp.IOContext;

import java.io.IOException;
import java.net.*;

/**
 *
 */
public class ReceiverUDP {

    private byte[] buf;
    private final DatagramSocket socket;

    /*------------------------------------------------Constructor-----------------------------------------------------*/

    /**
     * Instantiates a {@code ReceiverUDP} which listen on the {@code port}
     *
     * @param port is the port on which the {@code ReceiverUDP} can listen.
     * @throws IOException if the socket could not be opened, or the socket could not bind to the specified local port.
     */
    public ReceiverUDP(int port) throws IOException{
        this.socket = new DatagramSocket(port);
    }

    /**
     * Instantiates a {@code ReceiverUDP} which use the {@code socket} for listening.
     *
     * @param socket is the {@code DatagramSocket} for listening.
     */
    public ReceiverUDP(DatagramSocket socket){
        if(socket == null){
            throw new IllegalArgumentException("Socket passed in arguments is null");
        }
        this.socket = socket;
    }

    /*----------------------------------------------Getters & Setters-------------------------------------------------*/


    public int getPort(){
        return socket.getPort();
    }

    public DatagramSocket getSocket(){
        return socket;
    }

    /*----------------------------------------------------Methods-----------------------------------------------------*/


    /**
     * Blocks until a message is received on the socket when the {@code ReceiverUDP}
     * is started then returns the {@code DatagramPacket} received.
     *
     * @return the packet received by the socket.
     * @throws IOException if the server is not started.
     */
    public DatagramPacket receive() throws IOException {
        buf = new byte[1024000];
        DatagramPacket inPacket  = new DatagramPacket(buf, buf.length);
        socket.receive(inPacket);
        return inPacket;
    }

    /**
     * Blocks until a message is received on the socket if the {@code ReceiverUDP}
     * is started.
     *
     * @param pIgnoredAddress is an {@code InetAddress} to ignore.
     * @return the {@code DatagramPacket} received by the socket. It is {@code null}
     *      if the DatagramPacket received was sent by {@code pIgnoredAddress}.
     * @throws IOException if the {@code ReceiverUDP} is not started.
     */
    public DatagramPacket receive(InetAddress pIgnoredAddress) throws IOException {
            DatagramPacket inPacket  = receive();
            if(!inPacket.getAddress().equals(pIgnoredAddress)){
                return inPacket;
            }else{
                return null;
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
        }catch(Exception e){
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
        }catch(Exception e){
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
}