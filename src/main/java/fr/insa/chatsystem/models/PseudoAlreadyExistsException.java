package fr.insa.chatsystem.models;

public class PseudoAlreadyExistsException extends Exception {

    private final String name;

    public PseudoAlreadyExistsException(String name) {
      this.name = name;
    }

    @Override
    public String toString() {
        return "Pseudo is already used : "+name;
    }
}
