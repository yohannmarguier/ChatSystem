package fr.insa.chatsystem.net.transport.udp;

import java.net.DatagramSocket;
import java.net.SocketException;

public class IOContext {

    private final DatagramSocket socket;
    private final UDPEventManager manager;
    // LOGGER.

    public IOContext(int port){
        try {
            this.socket = new DatagramSocket(port);
        } catch (SocketException e) {
            throw new RuntimeException(e);
        }
        this.manager = new UDPEventManager();
    }

    public DatagramSocket getSocket(){
        return socket;
    }

    public UDPEventManager getManager() {
        return manager;
    }

}
