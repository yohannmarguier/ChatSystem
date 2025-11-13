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

        System.out.println( "\nDémarrage de ChatSystem\n" );

		// Initial port
		int port = 7777; // default
        // try{
        //     if (args != null && args.length > 0){
        //         port = Integer.parseInt(args[0]);
        //     }
        // }catch (NumberFormatException e){
        //     e.getStackTrace();
        // }

		int id = 0;
		String pseudo = "Efe";
		
		// Initialize Connection
		Connection connection = new Connection(port);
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