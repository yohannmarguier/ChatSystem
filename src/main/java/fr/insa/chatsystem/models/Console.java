package fr.insa.chatsystem.models;

public class Console {
    public static final Object LOCK = new Object();

    public static void println(String msg) {
        synchronized (LOCK) {
            System.out.println(msg);
        }
    }

    public static void print(String msg) {
        synchronized (LOCK) {
            System.out.print(msg);
        }
    }
}

