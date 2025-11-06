package fr.insa.chatsystem.models;

public class PseudoAlreadyExitExeption extends Exception {

    private final String name;

    public PseudoAlreadyExitExeption(String name) {
      this.name = name;
    }

    @Override
    public String toString() {
        return "Pseudo is already used : "+name;
    }
}
