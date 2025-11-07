package passalabombaserver;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Timer;
import java.util.TimerTask;
import javax.swing.*;

public class GameOperativeCenter {

    //=========================================================
    // Sezione: Costanti di Messaggistica (Protocollo)
    //=========================================================
    private static final String MSG_CONNECT = "CNN>";
    private static final String MSG_ACCEPT = "ACC";
    private static final String MSG_STATE = "STE>";
    private static final String MSG_WORD = "WRD>";
    private static final String MSG_WORD_OK = "YOK";
    private static final String MSG_LOG = "LOG>";
    private static final String MSG_NOT_OK = "NOK>";
    private static final String MSG_BOMB_EXPLODED = "BOM>";
    private static final String MSG_END_GAME = "END>";
    private static final String MSG_PENALTY_CARD = "PEN>";

    //=========================================================
    // Sezione: Variabili di Stato del Server/Gioco
    //=========================================================
    private ServerSocket sSock;
    private final ArrayList<ClientHandler> clients = new ArrayList<>();
    private static int nextClientId = 1;
    private volatile boolean serverRunning = false;
    private JTextArea t; // Area di testo per il log della GUI
    private JLabel l; // Label per visualizzare lo stato della partita

    //=========================================================
    // Sezione: Variabili di Stato del Gioco Passa la Bomba
    //=========================================================
    private static int maxS; // Numero massimo di carte penalita
    private int syllablesDrawnCount = 0;
    private String currentSyllable = "";
    private Integer currentConstraint = 0; // 0=Ovunque, 1=Inizio, 2=Fine
    private String currentPlayerNickname = "";
    private boolean gameInProgress = false;
    private final int serverPort;

    // Sezione: Variabili Sillabe
    private final List<String> ALL_SYLLABLES = List.of(
        "CA", "CO", "CU", "DA", "DE", "DI", "DO", "DU", "FA", "FE", "FI", "FO", "FU",
        "CRA", "CLI", "SCA", "SCH", "CHI", "GHI", "GLI", "GNA", "GNE", "GNI", "GNO", "GNU",
        "SCIA", "SCIE", "SCIO", "SPRE", "STRE", "STRON", "SGR", "SCLE", "SCRI", "SCUL"
    );
    private final ArrayList<String> availableSyllables = new ArrayList<>();

    // Sezione: Variabili Timer Bomba
    private Timer bombTimer;
    private final int MIN_BOMB_TIME = 10;
    private final int MAX_BOMB_TIME = 60;
    private int currentBombDuration;

    //=========================================================
    // Sezione: Costruttore
    //=========================================================
    public GameOperativeCenter(int port, JTextArea t, JLabel l) {
        this.serverPort = port;
        this.t = t;
        this.l = l;
        availableSyllables.addAll(ALL_SYLLABLES);
    }

    //---------------------------------------------------------
    // Sezione: Metodi di Gestione Server (Avvio/Stop/Log)
    //---------------------------------------------------------

    private void log(String message) {
        System.out.println("[SERVER] " + message);
    }
    private void logError(String message) {
        System.err.println("[SERVER ERROR] " + message);
    }

    /** Avvia il thread principale di ascolto del ServerSocket. */
    public void avviaServer() {
        if (serverRunning) return;
        new Thread(() -> {
            try {
                sSock = new ServerSocket(serverPort);
                serverRunning = true;
                log("Server avviato e in attesa di connessioni sulla porta " + serverPort + "...");
                while (serverRunning) {
                    Socket cSock = sSock.accept();
                    log("Nuova connessione accettata da: " + cSock.getInetAddress());
                    ClientHandler cH = new ClientHandler(cSock, this);
                    new Thread(cH).start();
                }
            } catch (IOException e) {
                if (serverRunning) logError("Errore fatale del server: " + e.getMessage());
                else log("ServerSocket chiuso intenzionalmente.");
            } finally {
                serverRunning = false;
                chiudiServerSocket();
            }
        }, "ServerListenerThread").start();
    }

    /** Ferma il server e chiude tutte le connessioni. */
    public void fermaServer() {
        if (!serverRunning) return;
        serverRunning = false;
        fermaTimerBomba();
        chiudiServerSocket();
        for (ClientHandler client : new ArrayList<>(clients)) {
            client.sendMessage(MSG_END_GAME + "Server spento.");
            client.close();
        }
        clients.clear();
        log("Richiesta di spegnimento del server inviata.");
    }

    private void chiudiServerSocket() {
        try {
            if (sSock != null && !sSock.isClosed()) sSock.close();
        } catch (IOException e) {
            logError("Errore durante la chiusura del ServerSocket: " + e.getMessage());
        }
    }

    //---------------------------------------------------------
    // Sezione: Metodi di Gestione Client e Connessioni
    //---------------------------------------------------------

    /** Aggiunge un nuovo client e notifica tutti. */
    public synchronized void aggiungiClient(ClientHandler handler) {
        handler.setId(nextClientId++);
        clients.add(handler);
        log(handler.getNickname() + " (ID: " + handler.getId() + ") aggiunto. Totale giocatori: " + clients.size());
        atxUpdate();
        if (gameInProgress) {
            handler.sendMessage(MSG_STATE + currentPlayerNickname + ";" + currentSyllable + ";" + currentConstraint);
            handler.sendMessage(MSG_LOG + "SERVER;La partita e' gia iniziata. Sei un osservatore.");
        }
    }

    /** Rimuove un client e gestisce il passaggio di turno se necessario. */
    public synchronized void rimuoviClient(ClientHandler handler) {
        clients.remove(handler);
        log(handler.getNickname() + " rimosso. Totale giocatori: " + clients.size());
        atxUpdate();
        if (clients.isEmpty()) {
            gameInProgress = false;
            currentPlayerNickname = "";
            currentSyllable = "";
            fermaTimerBomba();
            log("Nessun giocatore rimasto, il gioco e' stato terminato/resettato.");
        } else if (gameInProgress) {
            if (handler.getNickname().equals(currentPlayerNickname)) {
                passaTurno(handler);
            } else {
                broadcastStatoPartita();
            }
        }
    }

    /** Invia un messaggio a tutti i client connessi. */
    public synchronized void broadcast(String message) {
        for (ClientHandler client : clients) {
            client.sendMessage(message);
        }
    }

    /** Recupera un ClientHandler dato il nickname. */
    private ClientHandler getClientHandlerByNickname(String nickname) {
        for (ClientHandler client : clients) {
            if (client.getNickname().equals(nickname)) return client;
        }
        return null;
    }

    //---------------------------------------------------------
    // Sezione: Metodi di Gestione Stato Partita (Game Flow)
    //---------------------------------------------------------

    /** Avvia la partita, imposta la prima sillaba e il timer. */
    public synchronized void avviaPartita() {
        if (!serverRunning || gameInProgress || clients.size() < 2) return;
        gameInProgress = true;
        log("Il gioco sta per iniziare per " + clients.size() + " giocatori!");
        ClientHandler firstPlayer = clients.get(0);
        if (firstPlayer != null) {
            currentPlayerNickname = firstPlayer.getNickname();
        } else {
            logError("Nessun client trovato per impostare il primo turno.");
            gameInProgress = false;
            return;
        }
        currentSyllable = pescaSillabaCasuale();
        currentConstraint = pescaVincoloCasuale();
        log("Inizio Partita. Sillaba: " + currentSyllable + ", Vincolo: " + vincoloToString() + ", Primo turno: " + currentPlayerNickname);
        broadcast(MSG_LOG + "SERVER;La partita e' iniziata!");
        broadcastStatoPartita();
        avviaTimerBomba();
    }

    /** Passa il turno al giocatore successivo nel ciclo. */
    public synchronized void passaTurno(ClientHandler currentHandler) {
        fermaTimerBomba();

        if (clients.isEmpty()) {
            currentPlayerNickname = "";
            gameInProgress = false;
            return;
        }
        int currentIndex = -1;
        if (currentHandler != null) {
            for (int i = 0; i < clients.size(); i++) {
                if (clients.get(i).equals(currentHandler)) {
                    currentIndex = i;
                    break;
                }
            }
        }
        if (currentIndex == -1 || clients.size() == 1) {
            // Se il client non e' trovato o c'e' un solo client, torna al primo
            if (!clients.isEmpty()) currentPlayerNickname = clients.get(0).getNickname();
            else currentPlayerNickname = "";
        } else {
            // Calcola l'indice del prossimo giocatore nel ciclo
            int nextIndex = (currentIndex + 1) % clients.size();
            currentPlayerNickname = clients.get(nextIndex).getNickname();
        }

        log("Turno passato a: " + currentPlayerNickname);
        broadcastStatoPartita();
        avviaTimerBomba();
    }

    /** Gestisce l'evento di esplosione della bomba: assegna penalita e riavvia il turno. */
    private synchronized void esplosioneBomba(ClientHandler playerWhoFailed) {
        fermaTimerBomba();
        broadcast(MSG_BOMB_EXPLODED + playerWhoFailed.getNickname());
        log("BOMBA ESPLOSA per " + playerWhoFailed.getNickname());
        playerWhoFailed.addPenaltyCard(currentSyllable);
        atxUpdate();

        // Controllo fine partita (limite di penalita)
        if (syllablesDrawnCount >= maxS) {
            log("Limite di sillabe raggiunto (" + maxS + "). Fine del gioco.");
            gameInProgress = false;
            fermaTimerBomba();
            String winnerNickname = "Nessun vincitore.";

            // Determina il vincitore (minore penalita)
            if (!clients.isEmpty()) {
                ClientHandler winner = clients.get(0);
                int minPenalties = winner.getPenaltyCards().size();
                for (int i = 1; i < clients.size(); i++) {
                    ClientHandler current = clients.get(i);
                    if (current.getPenaltyCards().size() < minPenalties) {
                        minPenalties = current.getPenaltyCards().size();
                        winner = current;
                    }
                }
                winnerNickname = winner.getNickname();
            }
            broadcast(MSG_END_GAME + winnerNickname);
            return;
        }

        // Passa il turno e pesca una nuova sillaba/vincolo
        passaTurno(playerWhoFailed);
        currentSyllable = pescaSillabaCasuale();
        currentConstraint = pescaVincoloCasuale();

        log("Nuova fase dopo esplosione: Sillaba: " + currentSyllable + ", Vincolo: " + vincoloToString() + ", Prossimo turno: " + currentPlayerNickname);

        broadcastStatoPartita();
    }

    //---------------------------------------------------------
    // Sezione: Metodi di Gestione Sillabe
    //---------------------------------------------------------

    /** Pesca e rimuove una sillaba casuale dal pool. Ricarica se vuoto. */
    private String pescaSillabaCasuale() {
        syllablesDrawnCount++;
        Random rnd = new Random();
        if (availableSyllables.isEmpty()) {
            availableSyllables.addAll(ALL_SYLLABLES);
            log("Pool di sillabe ricaricato.");
        }
        return availableSyllables.remove(rnd.nextInt(availableSyllables.size()));
    }

    /** Pesca un vincolo casuale (0, 1 o 2). */
    private Integer pescaVincoloCasuale() {
        Random rnd = new Random();
        return rnd.nextInt(3);
    }

    /** Converte il vincolo numerico in una stringa descrittiva. */
    private String vincoloToString(){
        String strConstraint = "";
        switch (currentConstraint) {
            case 0:
                strConstraint = "Ovunque";
                break;
            case 1:
                strConstraint = "all'inizio";
                break;
            default:
                strConstraint = "alla fine";
                break;
        }
        return strConstraint;
    }

    //---------------------------------------------------------
    // Sezione: Metodi di Gestione Timer Bomba
    //---------------------------------------------------------

    /** Avvia il timer della bomba per una durata casuale. */
    private synchronized void avviaTimerBomba() {
        fermaTimerBomba();
        bombTimer = new Timer();
        Random rnd = new Random();
        currentBombDuration = rnd.nextInt(MAX_BOMB_TIME - MIN_BOMB_TIME + 1) + MIN_BOMB_TIME;
        log("Bomba attivata! Esplodera tra " + currentBombDuration + " secondi.");
        bombTimer.schedule(new TimerTask() {
            @Override
            public void run() {
                // Esecuzione sul thread della GUI per interagire con lo stato del gioco
                SwingUtilities.invokeLater(() -> {
                    ClientHandler currentPlayerHandler = getClientHandlerByNickname(currentPlayerNickname);
                    if (currentPlayerHandler != null && gameInProgress) {
                        log("Il timer della bomba e' scaduto!");
                        esplosioneBomba(currentPlayerHandler);
                    }
                });
            }
        }, currentBombDuration * 1000L); // Converte secondi in millisecondi
    }

    /** Cancella e ferma l'attuale timer della bomba. */
    private synchronized void fermaTimerBomba() {
        if (bombTimer != null) {
            bombTimer.cancel();
            bombTimer = null;
            log("Timer della bomba interrotto.");
        }
    }

    //---------------------------------------------------------
    // Sezione: Metodi di Query e Aggiornamento GUI
    //---------------------------------------------------------

    /** Aggiorna la JTextArea della GUI con l'elenco dei giocatori e le penalita. */
    public synchronized void atxUpdate(){
        String tot = "";
        for (ClientHandler c: clients) {
            String turnIndicator = c.getNickname().equals(currentPlayerNickname) ? " (TURNO)" : "";
            Integer penaltyCount = c.getPenaltyCards().size();
            String penaltyInfo = penaltyCount > 0 ? " [P: " + penaltyCount + "]" : "";
            tot += "Giocatore" + c.getId() + ", " + c.getNickname() + turnIndicator + penaltyInfo + "\n";
        }
        final String temp = tot;
        SwingUtilities.invokeLater(() -> {
            t.setText(temp);
        });
    }

    /** Invia lo stato attuale del gioco a tutti i client e aggiorna la JLabel della GUI. */
    private synchronized void broadcastStatoPartita() {
        String stateMessage = MSG_STATE + currentPlayerNickname + ";" + currentSyllable + ";" + currentConstraint;
        broadcast(stateMessage);
        log("Stato di gioco broadcastato: " + stateMessage);

        String uiText = "Turno: " + currentPlayerNickname + " | Sillaba: " + currentSyllable + " | Vincolo: " + vincoloToString();
        SwingUtilities.invokeLater(() -> {
            l.setText(uiText);
        });
        atxUpdate();
    }

    // Metodi Getter/Setter
    public void setMaxS(int maxS) { GameOperativeCenter.maxS = maxS; }
    public synchronized boolean isGameInProgress() { return gameInProgress; }
    public synchronized String getCurrentPlayerNickname() { return currentPlayerNickname; }
    public synchronized String getCurrentSyllable() { return currentSyllable; }

    //=========================================================
    // Sezione: Inner Class ClientHandler
    //=========================================================

    /** Gestisce la connessione individuale e l'interazione con un singolo client. */
    public class ClientHandler implements Runnable {
        private final Socket clientSocket;
        private BufferedReader in = null;
        private PrintWriter out = null;
        private Integer id;
        private String name = "";
        private final ArrayList<String> penaltyCards = new ArrayList<>();
        private GameOperativeCenter server;

        public ClientHandler(Socket socket, GameOperativeCenter server) {
            this.clientSocket = socket;
            this.server = server;
        }

        public void setId(Integer id) { this.id = id; }
        public void sendMessage(String message) { if (out != null) out.println(message); }

        /** Chiude il socket del client. */
        public void close() {
            try {
                if (clientSocket != null && !clientSocket.isClosed()) clientSocket.close();
            } catch (IOException e) {
                logError("Errore durante la chiusura del socket del client " + name + ": " + e.getMessage());
            }
        }

        @Override
        public void run() {
            try {
                out = new PrintWriter(clientSocket.getOutputStream(), true);
                in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));

                // Gestione del messaggio iniziale di connessione
                String connectionMessage = in.readLine();
                if (connectionMessage == null || !connectionMessage.startsWith(MSG_CONNECT)) {
                    sendMessage(MSG_NOT_OK + "Formato di connessione non valido. Usa: " + MSG_CONNECT + "[nome]");
                    throw new IOException("Il client ha inviato un messaggio di connessione non valido.");
                }
                name = connectionMessage.substring(MSG_CONNECT.length()).trim();

                server.aggiungiClient(this);
                out.println(MSG_ACCEPT);
                server.broadcast(MSG_LOG + "SERVER; Nuovo giocatore connesso: " + name);

                // Ciclo di ricezione messaggi
                String receivedMessage;
                while((receivedMessage = in.readLine()) != null) {
                    if (receivedMessage.startsWith(MSG_WORD)) {
                        String parola = receivedMessage.substring(MSG_WORD.length()).trim();

                        // Controlli preliminari
                        if (!server.isGameInProgress()) {
                            sendMessage(MSG_NOT_OK + "Il gioco non e' ancora iniziato.");
                            continue;
                        }
                        if (!name.equals(server.getCurrentPlayerNickname())) {
                            sendMessage(MSG_NOT_OK + "Non e' il tuo turno!");
                            continue;
                        }

                        // 1. Controllo Sillaba e Vincolo di Posizione (Lato Server)
                        String parolaUpper = parola.toUpperCase();
                        boolean isConstraintMet = false;
                        String vincoloDescrizione = "";

                        switch (server.currentConstraint) {
                            case 1: // Inizio
                                isConstraintMet = parolaUpper.startsWith(server.getCurrentSyllable().toUpperCase());
                                vincoloDescrizione = "all'inizio";
                                break;
                            case 2: // Fine
                                isConstraintMet = parolaUpper.endsWith(server.getCurrentSyllable().toUpperCase());
                                vincoloDescrizione = "alla fine";
                                break;
                            default: // Ovunque (0)
                                isConstraintMet = parolaUpper.contains(server.getCurrentSyllable().toUpperCase());
                                vincoloDescrizione = "ovunque";
                                break;
                        }

                        if (!isConstraintMet) {
                            sendMessage(MSG_NOT_OK + "La sillaba '" + server.getCurrentSyllable().toUpperCase() + "' deve essere " + vincoloDescrizione + " della parola!");
                            continue;
                        }

                        // 2. Convalida Admin (GUI - Richiede interazione)
                        final boolean[] parolaValidaWrapper = new boolean[1];
                        try {
                            final String vincoloDialog = server.vincoloToString();

                            SwingUtilities.invokeAndWait(() -> {
                                int dialogResult = JOptionPane.showConfirmDialog(null,
                                        "Il giocatore " + name + " ha proposto la parola: '" + parola +
                                        "' (Sillaba: " + server.getCurrentSyllable() +
                                        "; Vincolo: " + vincoloDialog + "). La parola e' valida?",
                                        "Convalida Parola", JOptionPane.YES_NO_OPTION);
                                parolaValidaWrapper[0] = (dialogResult == JOptionPane.YES_OPTION);
                            });
                        } catch (Exception e) {
                            server.logError("Errore durante la convalida della parola: " + e.getMessage());
                            parolaValidaWrapper[0] = false;
                        }
                        boolean parolaValida = parolaValidaWrapper[0];

                        if (parolaValida) {
                            sendMessage(MSG_WORD_OK);
                            server.broadcast(MSG_LOG + name + ";" + parola);
                            server.log("Parola accettata: " + name + " -> " + parola);
                            server.passaTurno(this);
                        } else {
                            sendMessage(MSG_NOT_OK + "Parola non valida o vincolo non rispettato");
                        }
                    } else {
                        sendMessage(MSG_NOT_OK + "Comando non riconosciuto. Usa " + MSG_WORD + "[parola]");
                    }
                }
            } catch (IOException e) {
                server.log("Disconnessione o Errore I/O per il client " + (name.isEmpty() ? "sconosciuto" : name) + ": " + e.getMessage());
            } finally {
                // Pulizia in caso di disconnessione
                close();
                if (!name.isEmpty()) {
                    server.rimuoviClient(this);
                    server.broadcast(MSG_LOG + "SERVER;" + name + " ha lasciato il gioco.");
                }
            }
        }

        // Metodi Getter/Setter di ClientHandler
        public String getNickname() { return name; }
        public Integer getId() { return id; }
        public ArrayList<String> getPenaltyCards() { return penaltyCards; }
        
        /** Aggiunge una carta penalita al giocatore e lo notifica. */
        public void addPenaltyCard(String syllable) {
            this.penaltyCards.add(syllable);
            server.log(name + " ha ricevuto la carta penalita: " + syllable);
            sendMessage(MSG_PENALTY_CARD + syllable);
        }
    }
}