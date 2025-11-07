package passalabombaserver;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import javax.swing.*;

/**
 * Coordinatore principale del server di gioco "Passa la Bomba".
 * Gestisce le connessioni dei client, lo stato della partita e il timer della bomba.
 */
public class GameOperativeCenter {

    //=========================================================
    // Sezione: Variabili di Stato del Server
    //=========================================================
    private ServerSocket serverSocket;
    private final ArrayList<ClientHandler> clients = new ArrayList<>();
    private static int nextClientId = 1;
    private volatile boolean serverRunning = false;
    private final int serverPort;
    
    // Componenti GUI
    private final JTextArea logTextArea;
    private final JLabel statusLabel;
    
    // Componenti del gioco
    private final GameState gameState;
    private final BombTimer bombTimer;

    //=========================================================
    // Sezione: Costruttore
    //=========================================================
    
    /**
     * Costruisce un nuovo centro operativo di gioco.
     * @param port Porta su cui il server ascolta
     * @param logTextArea Area di testo per i log della GUI
     * @param statusLabel Label per lo stato della partita
     */
    public GameOperativeCenter(int port, JTextArea logTextArea, JLabel statusLabel) {
        this.serverPort = port;
        this.logTextArea = logTextArea;
        this.statusLabel = statusLabel;
        this.gameState = new GameState();
        this.bombTimer = new BombTimer();
        
        // Imposta il listener per l'esplosione della bomba
        this.bombTimer.setExplosionListener(() -> {
            SwingUtilities.invokeLater(this::handleBombExplosion);
        });
    }

    //=========================================================
    // Sezione: Metodi di Gestione Server (Avvio/Stop/Log)
    //=========================================================

    /**
     * Registra un messaggio di log.
     * @param message Il messaggio da registrare
     */
    public void log(String message) {
        System.out.println("[SERVER] " + message);
    }
    
    /**
     * Registra un messaggio di errore.
     * @param message Il messaggio di errore
     */
    public void logError(String message) {
        System.err.println("[SERVER ERROR] " + message);
    }

    /**
     * Avvia il server e inizia ad ascoltare le connessioni.
     */
    public void avviaServer() {
        if (serverRunning) return;
        
        new Thread(() -> {
            try {
                serverSocket = new ServerSocket(serverPort);
                serverRunning = true;
                log("Server avviato e in attesa di connessioni sulla porta " + serverPort + "...");
                
                while (serverRunning) {
                    Socket clientSocket = serverSocket.accept();
                    log("Nuova connessione accettata da: " + clientSocket.getInetAddress());
                    
                    ClientHandler handler = new ClientHandler(clientSocket, this);
                    new Thread(handler).start();
                }
            } catch (IOException e) {
                if (serverRunning) {
                    logError("Errore fatale del server: " + e.getMessage());
                } else {
                    log("ServerSocket chiuso intenzionalmente.");
                }
            } finally {
                serverRunning = false;
                closeServerSocket();
            }
        }, "ServerListenerThread").start();
    }

    /**
     * Ferma il server e chiude tutte le connessioni.
     */
    public void fermaServer() {
        if (!serverRunning) return;
        
        serverRunning = false;
        bombTimer.stop();
        closeServerSocket();
        
        for (ClientHandler client : new ArrayList<>(clients)) {
            client.sendMessage(MessageProtocol.MSG_END_GAME + "Server spento.");
            client.close();
        }
        clients.clear();
        
        log("Richiesta di spegnimento del server inviata.");
    }

    /**
     * Chiude il ServerSocket.
     */
    private void closeServerSocket() {
        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
        } catch (IOException e) {
            logError("Errore durante la chiusura del ServerSocket: " + e.getMessage());
        }
    }

    //=========================================================
    // Sezione: Metodi di Gestione Client e Connessioni
    //=========================================================

    /**
     * Registra un nuovo client nel server.
     * @param handler Il gestore del client
     * @param nickname Il nickname del giocatore
     */
    public synchronized void registerClient(ClientHandler handler, String nickname) {
        handler.initializePlayer(nextClientId++, nickname);
        clients.add(handler);
        
        log(nickname + " (ID: " + handler.getId() + ") aggiunto. Totale giocatori: " + clients.size());
        updateGUI();
        
        if (gameState.isGameInProgress()) {
            sendGameStateToClient(handler);
            handler.sendMessage(MessageProtocol.MSG_LOG + "SERVER;La partita e' gia iniziata. Sei un osservatore.");
        }
    }

    /**
     * Rimuove un client dal server e gestisce il passaggio di turno se necessario.
     * @param handler Il gestore del client da rimuovere
     */
    public synchronized void unregisterClient(ClientHandler handler) {
        clients.remove(handler);
        
        log(handler.getNickname() + " rimosso. Totale giocatori: " + clients.size());
        updateGUI();
        
        if (clients.isEmpty()) {
            gameState.endGame();
            bombTimer.stop();
            log("Nessun giocatore rimasto, il gioco e' stato terminato/resettato.");
        } else if (gameState.isGameInProgress()) {
            if (handler.getNickname().equals(gameState.getCurrentPlayerNickname())) {
                passTurn(handler);
            } else {
                broadcastGameState();
            }
        }
    }

    /**
     * Invia un messaggio a tutti i client connessi.
     * @param message Il messaggio da inviare
     */
    public synchronized void broadcast(String message) {
        for (ClientHandler client : clients) {
            client.sendMessage(message);
        }
    }

    /**
     * Recupera un ClientHandler dato il nickname.
     * @param nickname Il nickname da cercare
     * @return Il ClientHandler trovato o null
     */
    private ClientHandler getClientByNickname(String nickname) {
        for (ClientHandler client : clients) {
            if (client.getNickname().equals(nickname)) {
                return client;
            }
        }
        return null;
    }

    //=========================================================
    // Sezione: Metodi di Gestione Stato Partita (Game Flow)
    //=========================================================

    /**
     * Avvia una nuova partita.
     */
    public synchronized void avviaPartita() {
        if (!serverRunning || gameState.isGameInProgress() || clients.size() < 2) {
            return;
        }
        
        log("Il gioco sta per iniziare per " + clients.size() + " giocatori!");
        
        ClientHandler firstPlayer = clients.get(0);
        if (firstPlayer == null) {
            logError("Nessun client trovato per impostare il primo turno.");
            return;
        }
        
        gameState.startGame(firstPlayer.getNickname());
        
        log("Inizio Partita. Sillaba: " + gameState.getCurrentSyllable() + 
            ", Vincolo: " + gameState.getConstraintDescription() + 
            ", Primo turno: " + gameState.getCurrentPlayerNickname());
        
        broadcast(MessageProtocol.MSG_LOG + "SERVER;La partita e' iniziata!");
        broadcastGameState();
        startBombTimer();
    }

    /**
     * Passa il turno al giocatore successivo.
     * @param currentHandler Il gestore del giocatore corrente
     */
    public synchronized void passTurn(ClientHandler currentHandler) {
        bombTimer.stop();

        if (clients.isEmpty()) {
            gameState.setCurrentPlayerNickname("");
            gameState.endGame();
            return;
        }
        
        int currentIndex = findClientIndex(currentHandler);
        int nextIndex = calculateNextPlayerIndex(currentIndex);
        
        String nextPlayerNickname = clients.get(nextIndex).getNickname();
        gameState.setCurrentPlayerNickname(nextPlayerNickname);

        log("Turno passato a: " + nextPlayerNickname);
        broadcastGameState();
        startBombTimer();
    }

    /**
     * Trova l'indice di un client nella lista.
     * @param handler Il client da cercare
     * @return L'indice del client o -1 se non trovato
     */
    private int findClientIndex(ClientHandler handler) {
        if (handler == null) return -1;
        
        for (int i = 0; i < clients.size(); i++) {
            if (clients.get(i).equals(handler)) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Calcola l'indice del prossimo giocatore.
     * @param currentIndex L'indice corrente
     * @return L'indice del prossimo giocatore
     */
    private int calculateNextPlayerIndex(int currentIndex) {
        if (currentIndex == -1 || clients.size() == 1) {
            return 0;
        }
        return (currentIndex + 1) % clients.size();
    }

    /**
     * Gestisce l'esplosione della bomba.
     */
    private synchronized void handleBombExplosion() {
        ClientHandler currentPlayer = getClientByNickname(gameState.getCurrentPlayerNickname());
        
        if (currentPlayer != null && gameState.isGameInProgress()) {
            log("Il timer della bomba e' scaduto!");
            processBombExplosion(currentPlayer);
        }
    }

    /**
     * Elabora l'esplosione della bomba per un giocatore.
     * @param player Il giocatore che subisce la penalità
     */
    private synchronized void processBombExplosion(ClientHandler player) {
        bombTimer.stop();
        
        broadcast(MessageProtocol.MSG_BOMB_EXPLODED + player.getNickname());
        log("BOMBA ESPLOSA per " + player.getNickname());
        
        player.addPenaltyCard(gameState.getCurrentSyllable());
        updateGUI();

        // Verifica fine partita
        if (gameState.isMaxPenaltyReached()) {
            endGameAndDeclareWinner();
            return;
        }

        // Continua la partita
        passTurn(player);
        gameState.drawNewSyllableAndConstraint();

        log("Nuova fase dopo esplosione: Sillaba: " + gameState.getCurrentSyllable() + 
            ", Vincolo: " + gameState.getConstraintDescription() + 
            ", Prossimo turno: " + gameState.getCurrentPlayerNickname());

        broadcastGameState();
    }

    /**
     * Termina la partita e dichiara il vincitore.
     */
    private void endGameAndDeclareWinner() {
        log("Limite di sillabe raggiunto (" + gameState.getMaxPenaltyCards() + "). Fine del gioco.");
        
        gameState.endGame();
        bombTimer.stop();
        
        String winnerNickname = determineWinner();
        broadcast(MessageProtocol.MSG_END_GAME + winnerNickname);
    }

    /**
     * Determina il vincitore della partita.
     * @return Il nickname del vincitore
     */
    private String determineWinner() {
        if (clients.isEmpty()) {
            return "Nessun vincitore.";
        }

        ClientHandler winner = clients.get(0);
        int minPenalties = winner.getPlayer().getPenaltyCount();
        
        for (int i = 1; i < clients.size(); i++) {
            ClientHandler current = clients.get(i);
            int currentPenalties = current.getPlayer().getPenaltyCount();
            
            if (currentPenalties < minPenalties) {
                minPenalties = currentPenalties;
                winner = current;
            }
        }
        
        return winner.getNickname();
    }

    //=========================================================
    // Sezione: Metodi di Gestione Timer Bomba
    //=========================================================

    /**
     * Avvia il timer della bomba.
     */
    private synchronized void startBombTimer() {
        int duration = bombTimer.start();
        log("Bomba attivata! Esplodera tra " + duration + " secondi.");
    }

    //=========================================================
    // Sezione: Metodi di Aggiornamento GUI e Stato
    //=========================================================

    /**
     * Aggiorna la GUI con lo stato corrente del gioco.
     */
    private synchronized void updateGUI() {
        updatePlayerListTextArea();
        updateStatusLabel();
    }

    /**
     * Aggiorna la JTextArea con l'elenco dei giocatori.
     */
    private synchronized void updatePlayerListTextArea() {
        StringBuilder playerList = new StringBuilder();
        
        for (ClientHandler client : clients) {
            String turnIndicator = client.getNickname().equals(gameState.getCurrentPlayerNickname()) ? " (TURNO)" : "";
            int penaltyCount = client.getPlayer().getPenaltyCount();
            String penaltyInfo = penaltyCount > 0 ? " [P: " + penaltyCount + "]" : "";
            
            playerList.append("Giocatore").append(client.getId())
                      .append(", ").append(client.getNickname())
                      .append(turnIndicator).append(penaltyInfo)
                      .append("\n");
        }
        
        String finalText = playerList.toString();
        SwingUtilities.invokeLater(() -> logTextArea.setText(finalText));
    }

    /**
     * Aggiorna la JLabel con lo stato della partita.
     */
    private synchronized void updateStatusLabel() {
        if (!gameState.isGameInProgress()) {
            SwingUtilities.invokeLater(() -> statusLabel.setText("Partita non iniziata"));
            return;
        }
        
        String statusText = "Turno: " + gameState.getCurrentPlayerNickname() + 
                          " | Sillaba: " + gameState.getCurrentSyllable() + 
                          " | Vincolo: " + gameState.getConstraintDescription();
        
        SwingUtilities.invokeLater(() -> statusLabel.setText(statusText));
    }

    /**
     * Invia lo stato del gioco a tutti i client.
     */
    private synchronized void broadcastGameState() {
        String stateMessage = MessageProtocol.MSG_STATE + 
                            gameState.getCurrentPlayerNickname() + ";" + 
                            gameState.getCurrentSyllable() + ";" + 
                            gameState.getCurrentConstraint();
        
        broadcast(stateMessage);
        log("Stato di gioco broadcastato: " + stateMessage);
        updateGUI();
    }

    /**
     * Invia lo stato del gioco a un singolo client.
     * @param handler Il client a cui inviare lo stato
     */
    private void sendGameStateToClient(ClientHandler handler) {
        String stateMessage = MessageProtocol.MSG_STATE + 
                            gameState.getCurrentPlayerNickname() + ";" + 
                            gameState.getCurrentSyllable() + ";" + 
                            gameState.getCurrentConstraint();
        handler.sendMessage(stateMessage);
    }

    //=========================================================
    // Sezione: Metodi Pubblici per ClientHandler
    //=========================================================

    /**
     * Verifica se una parola rispetta il vincolo corrente.
     * @param word La parola da verificare
     * @return true se la parola è valida
     */
    public boolean isWordValidForCurrentConstraint(String word) {
        return gameState.isWordValid(word);
    }

    //=========================================================
    // Sezione: Getter e Setter
    //=========================================================

    public void setMaxS(int maxS) {
        gameState.setMaxPenaltyCards(maxS);
    }
    
    public synchronized boolean isGameInProgress() {
        return gameState.isGameInProgress();
    }
    
    public synchronized String getCurrentPlayerNickname() {
        return gameState.getCurrentPlayerNickname();
    }
    
    public synchronized String getCurrentSyllable() {
        return gameState.getCurrentSyllable();
    }
    
    public synchronized String getCurrentConstraintDescription() {
        return gameState.getConstraintDescription();
    }

}