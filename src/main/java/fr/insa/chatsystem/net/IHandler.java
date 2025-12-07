package fr.insa.chatsystem.net;

public interface IHandler<T> {

    void process(T t);
}
