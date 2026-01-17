package fr.insa.chatsystem;

import java.io.IOException;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.util.Collections;
import java.util.Enumeration;
import java.util.Scanner;

import fr.insa.chatsystem.controllers.PeerNetworkManager;
import fr.insa.chatsystem.models.ContactList;
import fr.insa.chatsystem.models.PseudoAlreadyExistsException;
import jdk.jshell.spi.ExecutionControlProvider;

public class App
{
    public static int PORT = 8888;

    public static void main(String[] args)
    {
        if(args.length < 1) {
            System.err.println("Usage: java App <IP> <port>");
            System.exit(1);
        }

        App.printAddresses();

        System.out.println( "\nChatSystem Starting\n" );
        int id = Integer.parseInt(args[0]);
        boolean bValidPseudo = false;
        Scanner scanner = new Scanner(System.in);
        String pseudonym = null;

        // Initialize Connection
        PeerNetworkManager manager = new PeerNetworkManager(id, App.PORT);
        Runtime.getRuntime().addShutdownHook(new Thread(manager::stop));

        while(!bValidPseudo) {
            // Users informations
            System.out.println("---------------------------------------------------------------------------");
            System.out.print("Enter a pseudonym: ");
             pseudonym = scanner.nextLine();

            try {
                manager.start(pseudonym);
                bValidPseudo = true;
            } catch (IOException e) {
                e.printStackTrace();
            } catch (PseudoAlreadyExistsException e){
                System.out.println("Pseudo Already Exists");
            }
        }

        boolean bRunning = true;
        while(bRunning) {
            System.out.print(pseudonym +">>");
            String command =  scanner.nextLine();

            String[] arguments = command.split(" ");
            switch (arguments[0]) {
                case "quit":
                    bRunning = false;
                    manager.stop();
                    break;
                case "np":
                    if(arguments.length != 2) {
                        System.err.println("Wrong number of arguments : new-pseudonym <new-pseudonym>");
                    }
                    try{
                        bValidPseudo = manager.requestPseudo(arguments[1]);
                        if(bValidPseudo) {
                            pseudonym = arguments[1];
                            System.out.println("New pseudonym accepted");
                        }else{
                            System.out.println("New pseudonym not accepted");
                        }
                    }catch(IOException e){
                        e.printStackTrace();
                    }
                    break;
                case "ls":
                    ContactList.getInstance().print();
                    break;
                default:
                    System.out.println("Invalid command");
                    break;
            }
        }
    }

     public static void printAddresses(){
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
    }
}