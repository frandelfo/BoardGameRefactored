package passalabombaserver;

import java.util.Random;
import java.util.Timer;
import java.util.TimerTask;

/**
 * Gestisce il timer della bomba nel gioco "Passa la Bomba".
 * Il timer ha una durata casuale tra un minimo e un massimo di secondi.
 */
public class BombTimer {
    
    private static final int MIN_BOMB_TIME = 10; // secondi
    private static final int MAX_BOMB_TIME = 60; // secondi
    
    private Timer timer;
    private int currentDuration;
    private final Random random;
    private BombExplosionListener explosionListener;
    
    /**
     * Interfaccia per gestire l'evento di esplosione della bomba.
     */
    public interface BombExplosionListener {
        void onBombExploded();
    }
    
    /**
     * Costruisce un nuovo timer della bomba.
     */
    public BombTimer() {
        this.random = new Random();
        this.currentDuration = 0;
    }
    
    /**
     * Imposta il listener per l'evento di esplosione.
     * @param listener Il listener da chiamare quando la bomba esplode
     */
    public void setExplosionListener(BombExplosionListener listener) {
        this.explosionListener = listener;
    }
    
    /**
     * Avvia il timer della bomba con una durata casuale.
     * @return La durata in secondi del timer avviato
     */
    public int start() {
        stop(); // Ferma eventuali timer precedenti
        
        currentDuration = random.nextInt(MAX_BOMB_TIME - MIN_BOMB_TIME + 1) + MIN_BOMB_TIME;
        timer = new Timer();
        
        timer.schedule(new TimerTask() {
            @Override
            public void run() {
                if (explosionListener != null) {
                    explosionListener.onBombExploded();
                }
            }
        }, currentDuration * 1000L);
        
        return currentDuration;
    }
    
    /**
     * Ferma il timer della bomba se è attivo.
     */
    public void stop() {
        if (timer != null) {
            timer.cancel();
            timer = null;
        }
    }
    
    /**
     * Verifica se il timer è attualmente attivo.
     * @return true se il timer è attivo
     */
    public boolean isActive() {
        return timer != null;
    }
    
    /**
     * Restituisce la durata corrente del timer in secondi.
     * @return La durata in secondi
     */
    public int getCurrentDuration() {
        return currentDuration;
    }
}
