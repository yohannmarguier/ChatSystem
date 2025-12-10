package fr.insa.chatsystem.net.transport.udp.controllers;

import fr.insa.chatsystem.net.transport.message.DatagramMsg;
import fr.insa.chatsystem.net.transport.message.IMsgType;
import fr.insa.chatsystem.net.transport.udp.IOContext;
import fr.insa.chatsystem.net.transport.udp.UDPListerner;
import fr.insa.chatsystem.net.transport.udp.services.SenderUDP;
import fr.insa.chatsystem.net.transport.udp.services.ServerUDP;

import java.io.IOException;
import java.net.InetAddress;

public abstract class InterfaceUDP<T extends IMsgType> implements UDPListerner {

    protected int port;
    protected IOContext ioCxt;

    protected ServerUDP serverUDP;
    protected SenderUDP senderUDP;

    public InterfaceUDP(int port){
        this.port = port;
        this.ioCxt = new IOContext(port);

        this.serverUDP = new ServerUDP(ioCxt);
        this.senderUDP = new SenderUDP(ioCxt.getSocket());

        ioCxt.getManager().subscribe(this);
    }

    public void start() {
        try {
            senderUDP.open();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        serverUDP.listen();
    }

    public void stop(){
        senderUDP.close();
        serverUDP.listen();
    }

    public boolean send(DatagramMsg<T> msg){
        try {
            senderUDP.sendMessage(msg.toJSONString(), msg.getTargetAddress(), msg.getTargetPort());
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    public boolean broadcast(DatagramMsg<T> msg){
        try {
            senderUDP.BroadcastMessage(msg.toJSONString(), msg.getTargetPort());
            return true;
        } catch (IOException e) {
            return false;
        }
    }
}
