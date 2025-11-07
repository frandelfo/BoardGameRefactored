package passalabombaserver;

import javax.swing.JLabel;
import javax.swing.JTextArea;

/**
 * Esempio di utilizzo delle classi refactorizzate del server Passa la Bomba.
 * Questo file dimostra come inizializzare e utilizzare il sistema.
 */
public class UsageExample {
    
    public static void main(String[] args) {
        // 1. CREAZIONE COMPONENTI GUI
        // In un'applicazione reale, questi provengono dalla GUI
        JTextArea logTextArea = new JTextArea();
        JLabel statusLabel = new JLabel("Server non avviato");
        
        // 2. CREAZIONE DEL SERVER
        int serverPort = 12345;
        GameOperativeCenter server = new GameOperativeCenter(serverPort, logTextArea, statusLabel);
        
        // 3. CONFIGURAZIONE DEL GIOCO
        int maxPenaltyCards = 10; // Numero massimo di carte penalità prima della fine
        server.setMaxS(maxPenaltyCards);
        
        // 4. AVVIO DEL SERVER
        server.avviaServer();
        System.out.println("Server avviato sulla porta " + serverPort);
        
        // 5. AVVIO DELLA PARTITA (quando ci sono almeno 2 giocatori)
        // Questo normalmente viene chiamato da un bottone nella GUI
        // server.avviaPartita();
        
        // 6. FERMARE IL SERVER (quando necessario)
        // server.fermaServer();
        
        
        // =================================================================
        // ESEMPIO: Utilizzo delle singole classi in isolamento
        // =================================================================
        
        // --- Player ---
        Player player1 = new Player(1, "Mario");
        player1.addPenaltyCard("CA");
        player1.addPenaltyCard("TA");
        System.out.println(player1.getNickname() + " ha " + player1.getPenaltyCount() + " carte penalità");
        
        // --- GameState ---
        GameState gameState = new GameState();
        gameState.setMaxPenaltyCards(10);
        gameState.startGame("Mario");
        
        // Verifica se una parola è valida
        String testWord = "CASA";
        boolean isValid = gameState.isWordValid(testWord);
        System.out.println("La parola '" + testWord + "' è valida? " + isValid);
        System.out.println("Sillaba corrente: " + gameState.getCurrentSyllable());
        System.out.println("Vincolo: " + gameState.getConstraintDescription());
        
        // Pesca nuova sillaba
        gameState.drawNewSyllableAndConstraint();
        System.out.println("Nuova sillaba: " + gameState.getCurrentSyllable());
        
        // --- BombTimer ---
        BombTimer bombTimer = new BombTimer();
        bombTimer.setExplosionListener(() -> {
            System.out.println("💣 BOOM! La bomba è esplosa!");
        });
        
        // Avvia il timer (esploderà tra 10-60 secondi)
        int duration = bombTimer.start();
        System.out.println("Timer avviato per " + duration + " secondi");
        
        // Ferma il timer prima dell'esplosione
        // bombTimer.stop();
        
        // --- MessageProtocol ---
        // Utilizzo delle costanti del protocollo
        String connectionMessage = MessageProtocol.MSG_CONNECT + "Mario";
        System.out.println("Messaggio di connessione: " + connectionMessage);
        
        String stateMessage = MessageProtocol.MSG_STATE + "Mario;CA;0";
        System.out.println("Messaggio di stato: " + stateMessage);
        
        
        // =================================================================
        // ESEMPIO: Test del flusso di gioco
        // =================================================================
        
        demonstrateGameFlow();
    }
    
    /**
     * Dimostra il flusso completo di una partita simulata.
     */
    private static void demonstrateGameFlow() {
        System.out.println("\n=== SIMULAZIONE FLUSSO DI GIOCO ===\n");
        
        // 1. Creazione dello stato di gioco
        GameState game = new GameState();
        game.setMaxPenaltyCards(5);
        
        // 2. Creazione dei giocatori
        Player player1 = new Player(1, "Alice");
        Player player2 = new Player(2, "Bob");
        Player player3 = new Player(3, "Charlie");
        
        System.out.println("Giocatori creati:");
        System.out.println("- " + player1.getNickname());
        System.out.println("- " + player2.getNickname());
        System.out.println("- " + player3.getNickname());
        
        // 3. Inizio partita
        game.startGame(player1.getNickname());
        System.out.println("\n🎮 Partita iniziata!");
        System.out.println("Turno di: " + game.getCurrentPlayerNickname());
        System.out.println("Sillaba: " + game.getCurrentSyllable());
        System.out.println("Vincolo: " + game.getConstraintDescription());
        
        // 4. Simulazione di alcuni turni
        for (int turn = 1; turn <= 3; turn++) {
            System.out.println("\n--- Turno " + turn + " ---");
            
            // Giocatore corrente prova una parola
            String word = "CASA"; // In una partita reale, verrebbe dal client
            boolean isValid = game.isWordValid(word);
            
            if (isValid) {
                System.out.println("✓ Parola '" + word + "' accettata!");
                // Passa al turno successivo
                game.setCurrentPlayerNickname(getNextPlayer(game.getCurrentPlayerNickname(), 
                                                           new String[]{player1.getNickname(), 
                                                                       player2.getNickname(), 
                                                                       player3.getNickname()}));
                game.drawNewSyllableAndConstraint();
            } else {
                System.out.println("✗ Parola '" + word + "' rifiutata!");
                // Aggiungi carta penalità
                Player currentPlayer = getCurrentPlayer(game.getCurrentPlayerNickname(),
                                                       new Player[]{player1, player2, player3});
                if (currentPlayer != null) {
                    currentPlayer.addPenaltyCard(game.getCurrentSyllable());
                }
            }
            
            System.out.println("Prossimo turno: " + game.getCurrentPlayerNickname());
            System.out.println("Nuova sillaba: " + game.getCurrentSyllable());
        }
        
        // 5. Stampa statistiche finali
        System.out.println("\n=== STATISTICHE FINALI ===");
        System.out.println(player1.getNickname() + ": " + player1.getPenaltyCount() + " penalità");
        System.out.println(player2.getNickname() + ": " + player2.getPenaltyCount() + " penalità");
        System.out.println(player3.getNickname() + ": " + player3.getPenaltyCount() + " penalità");
        
        // 6. Fine partita
        game.endGame();
        System.out.println("\n🏁 Partita terminata!");
    }
    
    /**
     * Ottiene il nickname del prossimo giocatore.
     */
    private static String getNextPlayer(String currentPlayer, String[] players) {
        for (int i = 0; i < players.length; i++) {
            if (players[i].equals(currentPlayer)) {
                return players[(i + 1) % players.length];
            }
        }
        return players[0];
    }
    
    /**
     * Ottiene il Player con il nickname specificato.
     */
    private static Player getCurrentPlayer(String nickname, Player[] players) {
        for (Player player : players) {
            if (player.getNickname().equals(nickname)) {
                return player;
            }
        }
        return null;
    }
    
    
    // =================================================================
    // ESEMPIO: Test delle costanti del protocollo
    // =================================================================
    
    /**
     * Dimostra l'utilizzo delle costanti del protocollo.
     */
    @SuppressWarnings("unused")
    private static void demonstrateProtocol() {
        System.out.println("\n=== ESEMPI DI MESSAGGI DEL PROTOCOLLO ===\n");
        
        // Connessione
        String connectMsg = MessageProtocol.MSG_CONNECT + "PlayerName";
        System.out.println("Connessione: " + connectMsg);
        
        // Accettazione
        String acceptMsg = MessageProtocol.MSG_ACCEPT;
        System.out.println("Accettazione: " + acceptMsg);
        
        // Stato della partita
        String stateMsg = MessageProtocol.MSG_STATE + "PlayerName;CA;0";
        System.out.println("Stato: " + stateMsg);
        
        // Invio parola
        String wordMsg = MessageProtocol.MSG_WORD + "CASA";
        System.out.println("Parola: " + wordMsg);
        
        // Parola accettata
        String okMsg = MessageProtocol.MSG_WORD_OK;
        System.out.println("OK: " + okMsg);
        
        // Parola rifiutata
        String nokMsg = MessageProtocol.MSG_NOT_OK + "Motivo del rifiuto";
        System.out.println("NOK: " + nokMsg);
        
        // Log
        String logMsg = MessageProtocol.MSG_LOG + "PlayerName;PAROLA";
        System.out.println("Log: " + logMsg);
        
        // Bomba esplosa
        String bombMsg = MessageProtocol.MSG_BOMB_EXPLODED + "PlayerName";
        System.out.println("Bomba: " + bombMsg);
        
        // Carta penalità
        String penaltyMsg = MessageProtocol.MSG_PENALTY_CARD + "CA";
        System.out.println("Penalità: " + penaltyMsg);
        
        // Fine partita
        String endMsg = MessageProtocol.MSG_END_GAME + "WinnerName";
        System.out.println("Fine: " + endMsg);
    }
}
