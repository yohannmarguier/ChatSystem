package fr.insa.chatsystem.net.transport.udp.services;

import fr.insa.chatsystem.net.transport.message.DatagramMsg;
import fr.insa.chatsystem.net.transport.udp.IOContext;
import org.json.JSONException;
import org.json.JSONObject;

import java.net.DatagramPacket;
import java.net.SocketTimeoutException;
import java.util.ArrayList;

public class ServerUDP implements Runnable{

    private boolean bListening;
    private ReceiverUDP receiver;


    private ArrayList<String> ignoredAddresses;

    public ServerUDP(IOContext ioCxt){
        this.receiver = new ReceiverUDP(ioCxt);
    }

    public void listen() {
        this.bListening = true;

        /* Thread which listen for new connection */
        System.out.println("[CONNECTION] Listening for new connection!");
        while(bListening) {
            try {
                //ContactList.getInstance().print();
                DatagramPacket packet = this.receiver.receive();
                String data = new String(packet.getData(), 0, packet.getLength());
                JSONObject json = new JSONObject(data);
                DatagramMsg msg = DatagramMsg.fromJSON(json);
                if(!ignoredAddresses.contains(packet.getAddress().getHostAddress())){
                    this.process(msg);
                }
            } catch (SocketTimeoutException e) {
                this.receiver.resetTimeOut();
            }catch (JSONException e){
                System.out.println("[CONNECTION]: Packet received with invalid data");
            } catch (Exception e) {
                System.out.println("[CONNECTION]: Packet received is a response not a request ");
                System.out.println(e.getMessage());
                System.exit(-2);
            }
        }
    }

    public void stop() {
        bListening = false;
    }

    public boolean isListening() {
        return bListening;
    }

    public void process(DatagramMsg msg) {
        this.handler.process(msg);
    }

    public void reject(DatagramMsg msg) {

    }

    public void run() {
        this.listen();
    }
}
