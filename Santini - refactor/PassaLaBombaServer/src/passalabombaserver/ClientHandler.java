package passalabombaserver;

import java.io.*;
import java.net.Socket;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

/**
 * Gestisce la connessione e l'interazione con un singolo client.
 * Ogni istanza rappresenta un giocatore connesso al server.
 */
public class ClientHandler implements Runnable {
    
    private final Socket clientSocket;
    private final GameOperativeCenter server;
    private BufferedReader in;
    private PrintWriter out;
    private Player player;
    
    /**
     * Costruisce un nuovo handler per un client.
     * @param socket Il socket del client
     * @param server Il riferimento al server di gioco
     */
    public ClientHandler(Socket socket, GameOperativeCenter server) {
        this.clientSocket = socket;
        this.server = server;
    }
    
    /**
     * Inizializza il player associato a questo handler.
     * @param id ID del giocatore
     * @param nickname Nickname del giocatore
     */
    public void initializePlayer(Integer id, String nickname) {
        this.player = new Player(id, nickname);
    }
    
    /**
     * Invia un messaggio al client.
     * @param message Il messaggio da inviare
     */
    public void sendMessage(String message) {
        if (out != null) {
            out.println(message);
        }
    }
    
    /**
     * Chiude la connessione con il client.
     */
    public void close() {
        try {
            if (clientSocket != null && !clientSocket.isClosed()) {
                clientSocket.close();
            }
        } catch (IOException e) {
            System.err.println("Errore durante la chiusura del socket del client " + getNickname() + ": " + e.getMessage());
        }
    }
    
    @Override
    public void run() {
        try {
            out = new PrintWriter(clientSocket.getOutputStream(), true);
            in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
            
            // Gestione connessione iniziale
            if (!handleConnection()) {
                return;
            }
            
            // Ciclo di ricezione messaggi
            processMessages();
            
        } catch (IOException e) {
            System.out.println("[CLIENT] Disconnessione o Errore I/O per il client " + getNickname() + ": " + e.getMessage());
        } finally {
            cleanup();
        }
    }
    
    /**
     * Gestisce il messaggio iniziale di connessione.
     * @return true se la connessione è stata accettata
     * @throws IOException In caso di errori di I/O
     */
    private boolean handleConnection() throws IOException {
        String connectionMessage = in.readLine();
        
        if (connectionMessage == null || !connectionMessage.startsWith(MessageProtocol.MSG_CONNECT)) {
            sendMessage(MessageProtocol.MSG_NOT_OK + "Formato di connessione non valido. Usa: " + 
                       MessageProtocol.MSG_CONNECT + "[nome]");
            return false;
        }
        
        String nickname = connectionMessage.substring(MessageProtocol.MSG_CONNECT.length()).trim();
        server.registerClient(this, nickname);
        
        sendMessage(MessageProtocol.MSG_ACCEPT);
        server.broadcast(MessageProtocol.MSG_LOG + "SERVER; Nuovo giocatore connesso: " + nickname);
        
        return true;
    }
    
    /**
     * Elabora i messaggi ricevuti dal client.
     * @throws IOException In caso di errori di I/O
     */
    private void processMessages() throws IOException {
        String receivedMessage;
        
        while ((receivedMessage = in.readLine()) != null) {
            if (receivedMessage.startsWith(MessageProtocol.MSG_WORD)) {
                handleWordMessage(receivedMessage);
            } else {
                sendMessage(MessageProtocol.MSG_NOT_OK + "Comando non riconosciuto. Usa " + 
                           MessageProtocol.MSG_WORD + "[parola]");
            }
        }
    }
    
    /**
     * Gestisce il messaggio di invio parola dal client.
     * @param message Il messaggio ricevuto
     */
    private void handleWordMessage(String message) {
        String word = message.substring(MessageProtocol.MSG_WORD.length()).trim();
        
        // Verifica preliminari
        if (!server.isGameInProgress()) {
            sendMessage(MessageProtocol.MSG_NOT_OK + "Il gioco non e' ancora iniziato.");
            return;
        }
        
        if (!isMyTurn()) {
            sendMessage(MessageProtocol.MSG_NOT_OK + "Non e' il tuo turno!");
            return;
        }
        
        // Verifica vincolo della sillaba
        if (!server.isWordValidForCurrentConstraint(word)) {
            String constraintDesc = server.getCurrentConstraintDescription();
            sendMessage(MessageProtocol.MSG_NOT_OK + "La sillaba '" + 
                       server.getCurrentSyllable() + "' deve essere " + 
                       constraintDesc + " della parola!");
            return;
        }
        
        // Richiesta convalida admin
        if (requestAdminValidation(word)) {
            acceptWord(word);
        } else {
            rejectWord();
        }
    }
    
    /**
     * Verifica se è il turno di questo giocatore.
     * @return true se è il turno di questo giocatore
     */
    private boolean isMyTurn() {
        return getNickname().equals(server.getCurrentPlayerNickname());
    }
    
    /**
     * Richiede la convalida della parola all'amministratore tramite dialog.
     * @param word La parola da convalidare
     * @return true se la parola è stata approvata
     */
    private boolean requestAdminValidation(String word) {
        final boolean[] isValid = new boolean[1];
        
        try {
            SwingUtilities.invokeAndWait(() -> {
                int result = JOptionPane.showConfirmDialog(
                    null,
                    "Il giocatore " + getNickname() + " ha proposto la parola: '" + word +
                    "' (Sillaba: " + server.getCurrentSyllable() +
                    "; Vincolo: " + server.getCurrentConstraintDescription() + 
                    "). La parola e' valida?",
                    "Convalida Parola",
                    JOptionPane.YES_NO_OPTION
                );
                isValid[0] = (result == JOptionPane.YES_OPTION);
            });
        } catch (Exception e) {
            System.err.println("[SERVER ERROR] Errore durante la convalida della parola: " + e.getMessage());
            isValid[0] = false;
        }
        
        return isValid[0];
    }
    
    /**
     * Gestisce l'accettazione di una parola valida.
     * @param word La parola accettata
     */
    private void acceptWord(String word) {
        sendMessage(MessageProtocol.MSG_WORD_OK);
        server.broadcast(MessageProtocol.MSG_LOG + getNickname() + ";" + word);
        System.out.println("[SERVER] Parola accettata: " + getNickname() + " -> " + word);
        server.passTurn(this);
    }
    
    /**
     * Gestisce il rifiuto di una parola non valida.
     */
    private void rejectWord() {
        sendMessage(MessageProtocol.MSG_NOT_OK + "Parola non valida o vincolo non rispettato");
    }
    
    /**
     * Aggiunge una carta penalità al giocatore.
     * @param syllable La sillaba sulla carta penalità
     */
    public void addPenaltyCard(String syllable) {
        if (player != null) {
            player.addPenaltyCard(syllable);
            System.out.println("[SERVER] " + getNickname() + " ha ricevuto la carta penalita: " + syllable);
            sendMessage(MessageProtocol.MSG_PENALTY_CARD + syllable);
        }
    }
    
    /**
     * Operazioni di pulizia alla disconnessione.
     */
    private void cleanup() {
        close();
        if (player != null) {
            server.unregisterClient(this);
            server.broadcast(MessageProtocol.MSG_LOG + "SERVER;" + getNickname() + " ha lasciato il gioco.");
        }
    }
    
    // Getter
    public String getNickname() {
        return player != null ? player.getNickname() : "";
    }
    
    public Integer getId() {
        return player != null ? player.getId() : null;
    }
    
    /**
     * Restituisce il player associato a questo handler.
     * @return Il player
     */
    public Player getPlayer() {
        return player;
    }
}
