package fr.insa.chatsystem.net.discovery.core;

public enum DiscoveryState {

    CONNECTED(true),
    DISCONNECTED(false),
    WAITING_CONNECTION_RESPONSE(true),
    ACCEPTANCE_RECEIVED(false),
    REJECTION_RECEIVED(false),
    WAITING_PSEUDO_REQUEST_RESPONSE(true),
    VALID_PSEUDO_RECEIVED(false),
    INVALID_PSEUDO_RECEIVED(false),
    ;

    /** it informs if a State is compatible with listening the incoming message */
    private final boolean isAuthorizedListening;

    DiscoveryState(boolean isAuthorizedListening){
        this.isAuthorizedListening = isAuthorizedListening;
    }

    public boolean isAuthorizedListening() {
        return isAuthorizedListening;
    }

}
