package passalabombaserver;

/**
 * Classe che contiene tutte le costanti del protocollo di comunicazione
 * tra server e client per il gioco "Passa la Bomba".
 */
public class MessageProtocol {
    
    // Messaggi di Connessione
    public static final String MSG_CONNECT = "CNN>";
    public static final String MSG_ACCEPT = "ACC";
    
    // Messaggi di Stato
    public static final String MSG_STATE = "STE>";
    public static final String MSG_LOG = "LOG>";
    
    // Messaggi di Gioco
    public static final String MSG_WORD = "WRD>";
    public static final String MSG_WORD_OK = "YOK";
    public static final String MSG_NOT_OK = "NOK>";
    
    // Messaggi di Eventi
    public static final String MSG_BOMB_EXPLODED = "BOM>";
    public static final String MSG_END_GAME = "END>";
    public static final String MSG_PENALTY_CARD = "PEN>";
    
    // Costruttore privato per impedire istanziazione
    private MessageProtocol() {
        throw new UnsupportedOperationException("Questa è una classe di utilità e non può essere istanziata");
    }
}
