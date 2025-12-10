package fr.insa.chatsystem.net.transport.udp.services;

import fr.insa.chatsystem.net.transport.message.DatagramMsg;
import fr.insa.chatsystem.net.transport.udp.IOContext;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.SocketTimeoutException;
import java.util.ArrayList;

public final class ServerUDP implements Runnable{

    private boolean bListening;
    private final ReceiverUDP receiver;
    private final IOContext ioContext;


    private ArrayList<String> ignoredAddresses;

    public ServerUDP(IOContext ioCxt){
        this.receiver = new ReceiverUDP(ioCxt.getSocket());
        this.ioContext = ioCxt;
    }

    public void listen() {
        this.bListening = true;

        /* Thread which listen for new connection */
        System.out.println("[CONNECTION] Listening for new connection!");
        while(bListening) {
            try {
                //ContactList.getInstance().print();
                DatagramPacket packet = receiver.receive();
                if(!ignoredAddresses.contains(packet.getAddress().getHostAddress())) {
                    continue;
                }
                ioContext.getManager().notifyMsgReceived(packet);
            } catch (IOException e) {
                System.out.println("[SERVER-UDP] stopped listening : "+e.getMessage());
                return;
            }
        }
    }

    public void stop() {
        bListening = false;
    }

    public boolean isListening() {
        return bListening;
    }

    public void run() {
        this.listen();
    }
}
