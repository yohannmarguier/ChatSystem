
public class Server{

    private boolean running;
    byte[] buf;

    public Server(){
        DatagramSocket socket = new DatagramSocket(4445);
        running = true;
        buf = new byte[256];

        while (running) {
            DatagramPacket inPacket  = new DatagramPacket(buf, buf.length);
            socket.receive(inPacket);

            processInPacket(inPacket);


        }
    }

    public void processInPacket(DatagramPacket inPacket){
        String received = new String(inPacket.getData(), 0, inPacket.getLength());
        System.out.println("Received: " + received);

        if (received.equals("end")) {
            running = false;
            continue;
        }

        sendOutPacket(packet);
    }

    // send response to the client
    public void sendOutPacket(DatagramPacket packet){
        InetAddress senderAddress = inPacket.getAddress();
        int senderPort = inPacket.getPort();
        DatagramPacket outPacket = new DatagramPacket(buf, buf.length, senderAddress, senderPort);
        socket.send(outPacket);
    }
}