package passalabombaserver;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Gestisce lo stato della partita di "Passa la Bomba".
 * Include la gestione delle sillabe, dei vincoli e del turno corrente.
 */
public class GameState {
    
    // Vincoli posizionali
    public static final int CONSTRAINT_ANYWHERE = 0;
    public static final int CONSTRAINT_START = 1;
    public static final int CONSTRAINT_END = 2;
    
    // Lista completa delle sillabe disponibili
    private static final List<String> ALL_SYLLABLES = List.of(
        "CA", "CO", "CU", "DA", "DE", "DI", "DO", "DU", "FA", "FE", "FI", "FO", "FU",
        "CRA", "CLI", "SCA", "SCH", "CHI", "GHI", "GLI", "GNA", "GNE", "GNI", "GNO", "GNU",
        "SCIA", "SCIE", "SCIO", "SPRE", "STRE", "STRON", "SGR", "SCLE", "SCRI", "SCUL"
    );
    
    private final ArrayList<String> availableSyllables;
    private final Random random;
    
    // Stato corrente della partita
    private String currentSyllable;
    private Integer currentConstraint;
    private String currentPlayerNickname;
    private int syllablesDrawnCount;
    private int maxPenaltyCards;
    private boolean gameInProgress;
    
    /**
     * Costruisce un nuovo stato di gioco.
     */
    public GameState() {
        this.availableSyllables = new ArrayList<>(ALL_SYLLABLES);
        this.random = new Random();
        this.currentSyllable = "";
        this.currentConstraint = CONSTRAINT_ANYWHERE;
        this.currentPlayerNickname = "";
        this.syllablesDrawnCount = 0;
        this.maxPenaltyCards = 0;
        this.gameInProgress = false;
    }
    
    /**
     * Inizializza una nuova partita.
     * @param firstPlayerNickname Nickname del primo giocatore
     */
    public void startGame(String firstPlayerNickname) {
        this.gameInProgress = true;
        this.currentPlayerNickname = firstPlayerNickname;
        this.syllablesDrawnCount = 0;
        drawNewSyllableAndConstraint();
    }
    
    /**
     * Termina la partita.
     */
    public void endGame() {
        this.gameInProgress = false;
        this.currentPlayerNickname = "";
        this.currentSyllable = "";
    }
    
    /**
     * Pesca una nuova sillaba e un nuovo vincolo casuale.
     */
    public void drawNewSyllableAndConstraint() {
        this.currentSyllable = drawRandomSyllable();
        this.currentConstraint = drawRandomConstraint();
    }
    
    /**
     * Pesca una sillaba casuale dal pool disponibile.
     * Ricarica il pool se vuoto.
     * @return La sillaba pescata
     */
    private String drawRandomSyllable() {
        syllablesDrawnCount++;
        if (availableSyllables.isEmpty()) {
            availableSyllables.addAll(ALL_SYLLABLES);
        }
        int index = random.nextInt(availableSyllables.size());
        return availableSyllables.remove(index);
    }
    
    /**
     * Pesca un vincolo casuale (0, 1 o 2).
     * @return Il vincolo pescato
     */
    private Integer drawRandomConstraint() {
        return random.nextInt(3);
    }
    
    /**
     * Verifica se una parola rispetta il vincolo corrente.
     * @param word La parola da verificare
     * @return true se la parola rispetta il vincolo, false altrimenti
     */
    public boolean isWordValid(String word) {
        String wordUpper = word.toUpperCase();
        String syllableUpper = currentSyllable.toUpperCase();
        
        switch (currentConstraint) {
            case CONSTRAINT_START:
                return wordUpper.startsWith(syllableUpper);
            case CONSTRAINT_END:
                return wordUpper.endsWith(syllableUpper);
            case CONSTRAINT_ANYWHERE:
            default:
                return wordUpper.contains(syllableUpper);
        }
    }
    
    /**
     * Converte il vincolo corrente in una stringa descrittiva.
     * @return Descrizione del vincolo
     */
    public String getConstraintDescription() {
        switch (currentConstraint) {
            case CONSTRAINT_START:
                return "all'inizio";
            case CONSTRAINT_END:
                return "alla fine";
            case CONSTRAINT_ANYWHERE:
            default:
                return "ovunque";
        }
    }
    
    /**
     * Verifica se è stato raggiunto il limite massimo di carte penalità.
     * @return true se il limite è stato raggiunto
     */
    public boolean isMaxPenaltyReached() {
        return syllablesDrawnCount >= maxPenaltyCards;
    }
    
    // Getter e Setter
    public String getCurrentSyllable() {
        return currentSyllable;
    }
    
    public Integer getCurrentConstraint() {
        return currentConstraint;
    }
    
    public String getCurrentPlayerNickname() {
        return currentPlayerNickname;
    }
    
    public void setCurrentPlayerNickname(String nickname) {
        this.currentPlayerNickname = nickname;
    }
    
    public int getSyllablesDrawnCount() {
        return syllablesDrawnCount;
    }
    
    public boolean isGameInProgress() {
        return gameInProgress;
    }
    
    public void setMaxPenaltyCards(int max) {
        this.maxPenaltyCards = max;
    }
    
    public int getMaxPenaltyCards() {
        return maxPenaltyCards;
    }
}
