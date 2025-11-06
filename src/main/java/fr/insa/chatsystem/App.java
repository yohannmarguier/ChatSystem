package fr.insa.chatsystem;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.InetAddress;
import java.net.SocketException;

public class App
{
    public static void main( String[] args )
    {

        System.out.println( "\nDémarrage de ChatSystem\n" );

        // Test ListenerUDP
        ListenerUDP listener = new ListenerUDP(7777);
        new Thread(() -> {
        try {
            listener.start();
            while (listener.isRunning()) {
                try {
                    DatagramPacket paquet = listener.receive();
                    if (paquet == null) {
                        continue;
                    }
                    String message = new String(paquet.getData(), 0, paquet.getLength());
                    System.out.println(message);
                } catch (SocketException e) {
                    if (listener.isRunning()) {
                        e.printStackTrace();
                    }
                    break;
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        }).start();

        // Test SenderUDP
        try {
            SenderUDP sender = new SenderUDP(7777);
            //InetAddress addressDest = InetAddress.getByName("10.32.46.202");
            sender.BroadcastMessage("HELLO");
            //sender.wait(1000);
            sender.BroadcastMessage("ça va ?");
            sender.close();
        } catch (IOException e) {
            e.printStackTrace();
        }

    }
}