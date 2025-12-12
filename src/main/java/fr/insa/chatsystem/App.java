package fr.insa.chatsystem;

import java.io.IOException;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.net.UnknownHostException;
import java.util.Collections;
import java.util.Enumeration;
import java.util.Scanner;

import fr.insa.chatsystem.net.discovery.core.NetworkDiscoverer;
import fr.insa.chatsystem.net.discovery.models.ContactList;
import fr.insa.chatsystem.net.discovery.models.User;

public class App
{
    public static int PORT = 8888;

    public static void main(String[] args)
    {
        if(args.length < 1) {
            System.err.println("Usage: java App <IP> <port>");
            System.exit(1);
        }

        //App.printAddresses();
        System.out.println("Own Address :" + getOwnAddress());

        System.out.println( "\nChatSystem Starting\n" );
        int id = Integer.parseInt(args[0]);
        boolean bValidPseudo = false;
        Scanner scanner = new Scanner(System.in);
        String pseudonym = null;

        // Initialize Connection
        // Users informations
        System.out.println("---------------------------------------------------------------------------");
        System.out.print("Enter a pseudonym: ");
        pseudonym = scanner.nextLine();
        User hostUser;
        try {

            hostUser = new User(id , pseudonym, User.Type.host, InetAddress.getByName(getOwnAddress()), 8888);
        } catch (UnknownHostException e) {
            throw new RuntimeException(e);
        }
        NetworkDiscoverer discoverer = new NetworkDiscoverer(hostUser);
        //Runtime.getRuntime().addShutdownHook(new Thread(manager::stop));
        bValidPseudo = discoverer.connectAs(pseudonym);

        while(!bValidPseudo) {
            // Users informations
            System.out.println("---------------------------------------------------------------------------");
            System.out.print("Pseudo already Used : Enter a pseudonym: ");
            pseudonym = scanner.nextLine();
            bValidPseudo = discoverer.connectAs(pseudonym);
        }



        boolean bRunning = true;
        while(bRunning) {
            System.out.print(pseudonym +">>");
            String command =  scanner.nextLine();

            String[] arguments = command.split(" ");
            switch (arguments[0]) {
                case "quit":
                    bRunning = false;
                    discoverer.disconnected();
                    break;
                case "np":
                    if(arguments.length != 2) {
                        System.err.println("Wrong number of arguments : new-pseudonym <new-pseudonym>");
                    }

                    bValidPseudo = discoverer.changePseudo(arguments[1]);
                    if(bValidPseudo) {
                        pseudonym = arguments[1];
                        System.out.println("New pseudonym accepted");
                    }else{
                        System.out.println("New pseudonym not accepted");
                    }
                    break;
                case "ls":
                    ContactList.getInstance().print();
                    break;
                case "status":
                    discoverer.getState();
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

    public static String getOwnAddress(){
        try{
            Enumeration en = NetworkInterface.getNetworkInterfaces();
            while(en.hasMoreElements()){
                NetworkInterface ni=(NetworkInterface) en.nextElement();
                Enumeration ee = ni.getInetAddresses();
                for (InetAddress ia : Collections.list(ni.getInetAddresses())) {
                    String str = ia.getHostAddress();

                    // only addresses like xxx.xxx.xxx.xxx
                    if (str.matches("^([0-9]{1,3}\\.){3}[0-9]{1,3}$") && !str.equals("127.0.0.1")) {
                        return str;
                    }
                }
            }
        }catch (SocketException e){
            e.printStackTrace();
            return "";
        }
        return "";
    }
}