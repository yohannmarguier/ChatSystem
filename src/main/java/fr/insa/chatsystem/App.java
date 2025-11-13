package fr.insa.chatsystem;

import java.io.IOException;
import java.net.InetAddress;
import java.net.SocketException;

import fr.insa.chatsystem.controllers.Connection;
import fr.insa.chatsystem.models.PseudoAlreadyExistsException;

public class App
{
    public static void main(String[] args)
    {
        if(args.length < 2) {
            System.err.println("Usage: java App <IP> <port>");
            System.exit(1);
        }

        System.out.println( "\nChatSystem Starting\n" );

		// Initial port
        // try{
        //     if (args != null && args.length > 0){
        //         port = Integer.parseInt(args[0]);
        //     }
        // }catch (NumberFormatException e){
        //     e.getStackTrace();
        // }

		int id = Integer.parseInt(args[0]);
        int port = Integer.parseInt(args[1]);
		String pseudo = "UserTest" +  id;
		
		// Initialize Connection
		Connection connection = new Connection(port);
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            connection.stop();
        }));
		Thread t = new Thread(() -> {
            try {
                connection.start(id, pseudo);
            } catch (IOException e) {
                e.printStackTrace();
            } catch (PseudoAlreadyExistsException e){
                return;
            }
        }, "StartConnection");
		t.start();


    }
}