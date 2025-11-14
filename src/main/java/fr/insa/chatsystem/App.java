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
        // print local address
        try{
            Enumeration en = NetworkInterface.getNetworkInterfaces();
            while(en.hasMoreElements()){
                NetworkInterface ni=(NetworkInterface) en.nextElement();
                Enumeration ee = ni.getInetAddresses();
                while(ee.hasMoreElements()) {
                    InetAddress ia= (InetAddress) ee.nextElement();
                    String str = ia.getHostAddress();
                    if(7 <= str.length() && str.length() <= 15 && !str.equals("127.0.0.1") && !str.equals("0.0.0.0")){
                        System.out.println(str);
                    }

                }
            }
        }catch (SocketException e){
            e.printStackTrace();
        }

        if(args.length < 2) {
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