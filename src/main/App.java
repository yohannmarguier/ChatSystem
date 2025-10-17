package main;

import main.services.ListenerUDP;
import main.services.Server;

import java.io.IOException;

public class App
{
    public static void main( String[] args )
    {
        System.out.println( "Hello World!" );

        ListenerUDP listener = new ListenerUDP(7777);
        try {
            listener.start();
        }catch (IOException e){
            System.out.println("IO Exception raised");
        }

    }
}