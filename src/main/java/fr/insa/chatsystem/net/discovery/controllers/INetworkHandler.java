package fr.insa.chatsystem.net.discovery.controllers;

import fr.insa.chatsystem.net.IHandler;
import fr.insa.chatsystem.net.NetworkException;

public interface INetworkHandler<T> extends IHandler<T> {

    void onConnection(T t);
    void onAcceptConnection(T t);
    void onRejectConnection(T t) throws NetworkException;

    void onDisconnection(T t);

    void onPseudoRequet(T t);
    void onValidPseudo(T t);
    void onInvalidPseudo(T t);

    boolean isHandling();
}
