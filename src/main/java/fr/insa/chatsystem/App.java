package fr.insa.chatsystem;

import java.io.IOException;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.util.Collections;
import java.util.Enumeration;
import java.util.Scanner;

import fr.insa.chatsystem.controllers.PeerNetworkManager;
import fr.insa.chatsystem.models.PseudoAlreadyExistsException;

public class App
{
    public static void main(String[] args)
    {
        try{
            Enumeration en = NetworkInterface.getNetworkInterfaces();
            while(en.hasMoreElements()){
                NetworkInterface ni=(NetworkInterface) en.nextElement();
                Enumeration ee = ni.getInetAddresses();
                for (InetAddress ia : Collections.list(ni.getInetAddresses())) {
                    String str = ia.getHostAddress();

                    // only addresses like xxx.xxx.xxx.xxx
                    if (str.matches("^([0-9]{1,3}\\.){3}[0-9]{1,3}$") && !str.equals("127.0.0.1")) {
                        System.out.println(str);
                    }
                }
            }
        }catch (SocketException e){
            e.printStackTrace();
        }

        if(args.length < 1) {
            System.err.println("Usage: java App <IP> <port>");
            System.exit(1);
        }

        System.out.println( "\nChatSystem Starting\n" );
		int id = Integer.parseInt(args[0]);
        int port = 8888;
		
		// Initialize Connection
        PeerNetworkManager manager = new PeerNetworkManager(port);
        Runtime.getRuntime().addShutdownHook(new Thread(manager::stop));


        try {
            Scanner scanner = new Scanner(System.in);

            System.out.print("Enter a pseudonym: ");
            String pseudonym = scanner.nextLine();
            manager.start(id, pseudonym);
        } catch (IOException e) {
            e.printStackTrace();
        } catch (PseudoAlreadyExistsException e){
            System.out.println("Pseudo Exists");
        }

    }
}