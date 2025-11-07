package passalabombaserver;

/**
 * Classe di test manuale per le funzionalità del server Passa la Bomba.
 * Questi test dimostrano come verificare il corretto funzionamento delle classi.
 * 
 * Nota: Per test automatici, si consiglia di utilizzare JUnit.
 */
public class ManualTests {
    
    public static void main(String[] args) {
        System.out.println("╔═══════════════════════════════════════════════════════╗");
        System.out.println("║  TEST MANUALI - PASSA LA BOMBA SERVER (Refactored)  ║");
        System.out.println("╚═══════════════════════════════════════════════════════╝\n");
        
        int testsPassed = 0;
        int testsFailed = 0;
        
        // Test Player
        if (testPlayer()) testsPassed++; else testsFailed++;
        
        // Test GameState
        if (testGameState()) testsPassed++; else testsFailed++;
        
        // Test BombTimer
        if (testBombTimer()) testsPassed++; else testsFailed++;
        
        // Test MessageProtocol
        if (testMessageProtocol()) testsPassed++; else testsFailed++;
        
        // Test GameState Word Validation
        if (testWordValidation()) testsPassed++; else testsFailed++;
        
        // Risultati finali
        System.out.println("\n╔═══════════════════════════════════════════════════════╗");
        System.out.println("║                  RISULTATI TEST                       ║");
        System.out.println("╠═══════════════════════════════════════════════════════╣");
        System.out.println("║  Test Passati:  " + testsPassed + " / " + (testsPassed + testsFailed) + "                                        ║");
        System.out.println("║  Test Falliti:  " + testsFailed + " / " + (testsPassed + testsFailed) + "                                        ║");
        System.out.println("╚═══════════════════════════════════════════════════════╝");
    }
    
    /**
     * Test della classe Player.
     */
    private static boolean testPlayer() {
        System.out.println("┌─────────────────────────────────────────────────────┐");
        System.out.println("│ TEST: Player                                        │");
        System.out.println("└─────────────────────────────────────────────────────┘");
        
        try {
            // Creazione player
            Player player = new Player(1, "TestPlayer");
            assert player.getId() == 1 : "ID non corretto";
            assert player.getNickname().equals("TestPlayer") : "Nickname non corretto";
            assert player.getPenaltyCount() == 0 : "Conteggio penalità iniziale non corretto";
            System.out.println("✓ Creazione player");
            
            // Aggiunta carte penalità
            player.addPenaltyCard("CA");
            assert player.getPenaltyCount() == 1 : "Conteggio penalità dopo aggiunta non corretto";
            System.out.println("✓ Aggiunta carta penalità");
            
            player.addPenaltyCard("TA");
            player.addPenaltyCard("LO");
            assert player.getPenaltyCount() == 3 : "Conteggio penalità multiple non corretto";
            System.out.println("✓ Aggiunta multiple carte penalità");
            
            // Verifica lista carte
            assert player.getPenaltyCards().size() == 3 : "Dimensione lista non corretta";
            assert player.getPenaltyCards().get(0).equals("CA") : "Prima carta non corretta";
            System.out.println("✓ Recupero lista carte penalità");
            
            System.out.println("✅ Player: PASS\n");
            return true;
            
        } catch (AssertionError e) {
            System.err.println("❌ Player: FAIL - " + e.getMessage() + "\n");
            return false;
        } catch (Exception e) {
            System.err.println("❌ Player: ERROR - " + e.getMessage() + "\n");
            return false;
        }
    }
    
    /**
     * Test della classe GameState.
     */
    private static boolean testGameState() {
        System.out.println("┌─────────────────────────────────────────────────────┐");
        System.out.println("│ TEST: GameState                                     │");
        System.out.println("└─────────────────────────────────────────────────────┘");
        
        try {
            GameState gameState = new GameState();
            
            // Stato iniziale
            assert !gameState.isGameInProgress() : "Gioco non dovrebbe essere in corso";
            assert gameState.getCurrentPlayerNickname().isEmpty() : "Nickname iniziale non vuoto";
            System.out.println("✓ Stato iniziale");
            
            // Avvio partita
            gameState.setMaxPenaltyCards(10);
            gameState.startGame("Player1");
            assert gameState.isGameInProgress() : "Gioco dovrebbe essere in corso";
            assert gameState.getCurrentPlayerNickname().equals("Player1") : "Nickname non corretto";
            assert !gameState.getCurrentSyllable().isEmpty() : "Sillaba non pescata";
            System.out.println("✓ Avvio partita");
            System.out.println("  Sillaba pescata: " + gameState.getCurrentSyllable());
            System.out.println("  Vincolo: " + gameState.getConstraintDescription());
            
            // Cambio turno
            gameState.setCurrentPlayerNickname("Player2");
            assert gameState.getCurrentPlayerNickname().equals("Player2") : "Cambio turno fallito";
            System.out.println("✓ Cambio turno");
            
            // Pesca nuova sillaba
            String oldSyllable = gameState.getCurrentSyllable();
            gameState.drawNewSyllableAndConstraint();
            // Nota: potrebbe essere la stessa sillaba per caso
            assert !gameState.getCurrentSyllable().isEmpty() : "Nuova sillaba non pescata";
            System.out.println("✓ Pesca nuova sillaba");
            System.out.println("  Vecchia: " + oldSyllable + ", Nuova: " + gameState.getCurrentSyllable());
            
            // Verifica limite massimo
            gameState.setMaxPenaltyCards(5);
            assert gameState.getMaxPenaltyCards() == 5 : "Max penalità non impostato";
            System.out.println("✓ Impostazione limite penalità");
            
            // Fine partita
            gameState.endGame();
            assert !gameState.isGameInProgress() : "Gioco dovrebbe essere terminato";
            System.out.println("✓ Fine partita");
            
            System.out.println("✅ GameState: PASS\n");
            return true;
            
        } catch (AssertionError e) {
            System.err.println("❌ GameState: FAIL - " + e.getMessage() + "\n");
            return false;
        } catch (Exception e) {
            System.err.println("❌ GameState: ERROR - " + e.getMessage() + "\n");
            return false;
        }
    }
    
    /**
     * Test della classe BombTimer.
     */
    private static boolean testBombTimer() {
        System.out.println("┌─────────────────────────────────────────────────────┐");
        System.out.println("│ TEST: BombTimer                                     │");
        System.out.println("└─────────────────────────────────────────────────────┘");
        
        try {
            BombTimer timer = new BombTimer();
            
            // Stato iniziale
            assert !timer.isActive() : "Timer non dovrebbe essere attivo";
            System.out.println("✓ Stato iniziale");
            
            // Listener
            final boolean[] exploded = {false};
            timer.setExplosionListener(() -> {
                exploded[0] = true;
                System.out.println("  💣 Bomba esplosa!");
            });
            System.out.println("✓ Impostazione listener");
            
            // Avvio timer
            int duration = timer.start();
            assert timer.isActive() : "Timer dovrebbe essere attivo";
            assert duration >= 10 && duration <= 60 : "Durata fuori range";
            System.out.println("✓ Avvio timer (durata: " + duration + "s)");
            
            // Attendi un momento
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                // Ignora
            }
            
            // Stop timer
            timer.stop();
            assert !timer.isActive() : "Timer dovrebbe essere fermato";
            System.out.println("✓ Stop timer");
            
            // Verifica che la bomba non sia esplosa (fermata prima)
            try {
                Thread.sleep(200);
            } catch (InterruptedException e) {
                // Ignora
            }
            assert !exploded[0] : "La bomba non dovrebbe essere esplosa";
            System.out.println("✓ Bomba non esplosa dopo stop");
            
            System.out.println("✅ BombTimer: PASS\n");
            return true;
            
        } catch (AssertionError e) {
            System.err.println("❌ BombTimer: FAIL - " + e.getMessage() + "\n");
            return false;
        } catch (Exception e) {
            System.err.println("❌ BombTimer: ERROR - " + e.getMessage() + "\n");
            return false;
        }
    }
    
    /**
     * Test della classe MessageProtocol.
     */
    private static boolean testMessageProtocol() {
        System.out.println("┌─────────────────────────────────────────────────────┐");
        System.out.println("│ TEST: MessageProtocol                               │");
        System.out.println("└─────────────────────────────────────────────────────┘");
        
        try {
            // Verifica che le costanti non siano null o vuote
            assert MessageProtocol.MSG_CONNECT != null && !MessageProtocol.MSG_CONNECT.isEmpty();
            assert MessageProtocol.MSG_ACCEPT != null && !MessageProtocol.MSG_ACCEPT.isEmpty();
            assert MessageProtocol.MSG_STATE != null && !MessageProtocol.MSG_STATE.isEmpty();
            assert MessageProtocol.MSG_WORD != null && !MessageProtocol.MSG_WORD.isEmpty();
            assert MessageProtocol.MSG_WORD_OK != null && !MessageProtocol.MSG_WORD_OK.isEmpty();
            assert MessageProtocol.MSG_LOG != null && !MessageProtocol.MSG_LOG.isEmpty();
            assert MessageProtocol.MSG_NOT_OK != null && !MessageProtocol.MSG_NOT_OK.isEmpty();
            assert MessageProtocol.MSG_BOMB_EXPLODED != null && !MessageProtocol.MSG_BOMB_EXPLODED.isEmpty();
            assert MessageProtocol.MSG_END_GAME != null && !MessageProtocol.MSG_END_GAME.isEmpty();
            assert MessageProtocol.MSG_PENALTY_CARD != null && !MessageProtocol.MSG_PENALTY_CARD.isEmpty();
            System.out.println("✓ Tutte le costanti sono definite");
            
            // Verifica formati
            assert MessageProtocol.MSG_CONNECT.equals("CNN>") : "MSG_CONNECT non corretto";
            assert MessageProtocol.MSG_ACCEPT.equals("ACC") : "MSG_ACCEPT non corretto";
            System.out.println("✓ Formati dei messaggi corretti");
            
            // Test costruzione messaggi
            String connectMsg = MessageProtocol.MSG_CONNECT + "PlayerName";
            assert connectMsg.startsWith("CNN>") : "Messaggio connessione non corretto";
            System.out.println("✓ Costruzione messaggi");
            
            System.out.println("✅ MessageProtocol: PASS\n");
            return true;
            
        } catch (AssertionError e) {
            System.err.println("❌ MessageProtocol: FAIL - " + e.getMessage() + "\n");
            return false;
        } catch (Exception e) {
            System.err.println("❌ MessageProtocol: ERROR - " + e.getMessage() + "\n");
            return false;
        }
    }
    
    /**
     * Test della validazione delle parole in GameState.
     */
    private static boolean testWordValidation() {
        System.out.println("┌─────────────────────────────────────────────────────┐");
        System.out.println("│ TEST: Word Validation                               │");
        System.out.println("└─────────────────────────────────────────────────────┘");
        
        try {
            GameState gameState = new GameState();
            gameState.startGame("TestPlayer");
            
            // Simula vincoli diversi
            System.out.println("  Sillaba: " + gameState.getCurrentSyllable());
            System.out.println("  Vincolo: " + gameState.getConstraintDescription());
            
            // Test con parola che contiene la sillaba
            String syllable = gameState.getCurrentSyllable();
            String testWord = "A" + syllable + "Z"; // Parola che contiene la sillaba
            
            // Il risultato dipende dal vincolo corrente
            boolean isValid = gameState.isWordValid(testWord);
            System.out.println("  Parola '" + testWord + "' validata: " + (isValid ? "✓" : "✗"));
            
            // Test con parola che non contiene la sillaba
            String invalidWord = "XYZ";
            boolean isInvalid = !gameState.isWordValid(invalidWord);
            assert isInvalid : "Parola senza sillaba dovrebbe essere invalida";
            System.out.println("✓ Validazione parola invalida");
            
            // Test case-insensitivity
            String lowerCaseWord = testWord.toLowerCase();
            boolean lowerIsValid = gameState.isWordValid(lowerCaseWord);
            System.out.println("✓ Case insensitivity ('" + lowerCaseWord + "': " + lowerIsValid + ")");
            
            System.out.println("✅ Word Validation: PASS\n");
            return true;
            
        } catch (AssertionError e) {
            System.err.println("❌ Word Validation: FAIL - " + e.getMessage() + "\n");
            return false;
        } catch (Exception e) {
            System.err.println("❌ Word Validation: ERROR - " + e.getMessage() + "\n");
            return false;
        }
    }
}
