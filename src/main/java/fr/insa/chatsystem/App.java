package fr.insa.chatsystem;

import java.io.IOException;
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
        } catch (IOException e) {
            e.printStackTrace();
        }
        }).start();

        // Test SenderUDP
        try {
            SenderUDP sender = new SenderUDP(7777);
            InetAddress addressDest = InetAddress.getByName("10.32.46.202");
            sender.sendMessage("HELLO",addressDest);
            sender.close();
        } catch (IOException e) {
            e.printStackTrace();
        }

    }
}