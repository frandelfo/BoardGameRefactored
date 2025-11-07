package passalabombaserver;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Rappresenta un giocatore nel gioco "Passa la Bomba".
 * Contiene informazioni sul nickname e sulle carte penalità ricevute.
 */
public class Player {
    
    private final Integer id;
    private final String nickname;
    private final ArrayList<String> penaltyCards;
    
    /**
     * Costruisce un nuovo giocatore.
     * @param id ID univoco del giocatore
     * @param nickname Nome del giocatore
     */
    public Player(Integer id, String nickname) {
        this.id = id;
        this.nickname = nickname;
        this.penaltyCards = new ArrayList<>();
    }
    
    /**
     * Aggiunge una carta penalità al giocatore.
     * @param syllable La sillaba sulla carta penalità
     */
    public void addPenaltyCard(String syllable) {
        penaltyCards.add(syllable);
    }
    
    /**
     * Restituisce il numero di carte penalità del giocatore.
     * @return Il numero di carte penalità
     */
    public int getPenaltyCount() {
        return penaltyCards.size();
    }
    
    /**
     * Restituisce una lista immutabile delle carte penalità.
     * @return Lista delle carte penalità
     */
    public List<String> getPenaltyCards() {
        return Collections.unmodifiableList(penaltyCards);
    }
    
    // Getter
    public Integer getId() {
        return id;
    }
    
    public String getNickname() {
        return nickname;
    }
    
    @Override
    public String toString() {
        return "Player{id=" + id + ", nickname='" + nickname + "', penalties=" + penaltyCards.size() + "}";
    }
}
