package fr.insa.chatsystem;

import java.io.IOException;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.util.Enumeration;

import fr.insa.chatsystem.controllers.PeerNetworkManager;
import fr.insa.chatsystem.models.PseudoAlreadyExistsException;

public class App
{
    public static void main(String[] args)
    {
        if(args.length < 1) {
            System.err.println("Usage: java App <IP> <port>");
            System.exit(1);
        }

        System.out.println( "\nChatSystem Starting\n" );
		int id = Integer.parseInt(args[0]);
        int port = 8888;
		String pseudo = "UserTest" +  id;
		
		// Initialize Connection
        PeerNetworkManager manager = new PeerNetworkManager(port);
        Runtime.getRuntime().addShutdownHook(new Thread(manager::stop));

		Thread t = new Thread(() -> {
            try {
                manager.start(id, pseudo);
            } catch (IOException e) {
                e.printStackTrace();
            } catch (PseudoAlreadyExistsException e){
                System.out.println("Pseudo Exists");
            }
        }, "StartConnection");
		t.start();


    }
}