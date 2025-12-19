package fr.insa.chatsystem.gui.ui.controller;

/** Controller contract used by the UI to validate/connect a pseudo. */
public interface PseudoController {

    /**
     * Try to connect using the provided pseudo.
     * @param pseudo candidate nickname
     * @return true if accepted and connection succeeded
     */
    boolean connect(String pseudo);

}
