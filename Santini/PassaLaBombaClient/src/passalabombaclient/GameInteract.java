package passalabombaclient;

import java.io.*;
import java.net.Socket;
import javax.swing.SwingUtilities;

public class GameInteract {

    // Costanti
    private static final String MSG_CONNECT = "CNN>";
    private static final String MSG_WORD = "WRD>";
    private static final String addr = "127.0.0.1";
    private static final int port = 3333;

    // Stato della Connessione/Gioco
    private Socket socket;
    private BufferedReader in;
    private PrintWriter serverOut;
    private Thread receiveThread;

    private String pName;
    private volatile boolean tryingToConnect = false;
    private boolean gameStarted = false;

    // Costruttore
    public GameInteract(String pName) {
        this.pName = pName;
    }

    // Gestione Connessione
    /**
     * Tenta di connettersi al server in un thread separato.
     * In caso di successo, invia il nickname e avvia il thread di ricezione.
     * In caso di fallimento, ritenta dopo 3 secondi.
     * @param nickname Il nickname del giocatore.
     */
    public void connectToServer(String nickname) {
        if (tryingToConnect) return;
        tryingToConnect = true;

        new Thread(() -> {
            while (tryingToConnect) {
                try {
                    System.out.println("[CLIENT] Tentativo di connessione al server...");
                    socket = new Socket(addr, port);
                    in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                    serverOut = new PrintWriter(socket.getOutputStream(), true);
                    serverOut.println(MSG_CONNECT + nickname);

                    tryingToConnect = false;

                    // Interrompe e pulisce il vecchio thread di ricezione se attivo
                    if (receiveThread != null && receiveThread.isAlive()) {
                        receiveThread.interrupt();
                    }

                    // Avvia il thread per la ricezione continua di messaggi
                    receiveThread = new Thread(() -> {
                        try {
                            String response;
                            while ((response = in.readLine()) != null) {
                                protocolMessage(response);
                            }
                        } catch (IOException e) {
                            if (tryingToConnect) {
                                System.err.println("[CLIENT ERROR] Errore nel thread di ricezione per " + nickname + ": " + e.getMessage());
                                closeConnection();
                                gameStarted = false;
                                connectToServer(nickname); // Tentativo di riconnessione
                            } else {
                                System.out.println("[CLIENT] Thread di ricezione terminato (connessione chiusa).");
                            }
                        }
                    }, "ClientReceiveThread-" + nickname);
                    receiveThread.start();
                    break; // Esci dal ciclo while (tryingToConnect) dopo la connessione

                } catch (IOException e) {
                    System.err.println("[CLIENT ERROR] Connessione al server fallita: " + e.getMessage());
                    try {
                        Thread.sleep(3000); // Ritenta dopo 3 secondi
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        System.out.println("[CLIENT] Tentativo di riconnessione interrotto.");
                        tryingToConnect = false;
                        break;
                    }
                }
            }
        }, "ClientConnectThread-" + nickname).start();
    }

    /**
     * Chiude la connessione, interrompe il thread di ricezione e pulisce le risorse.
     */
    public void closeConnection() {
        tryingToConnect = false;
        if (receiveThread != null && receiveThread.isAlive()) {
            receiveThread.interrupt();
        }
        try {
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
        } catch (IOException e) {
            System.err.println("Errore durante la chiusura del socket: " + e.getMessage());
        } finally {
            socket = null;
            in = null;
            serverOut = null;
            gameStarted = false;
        }
    }

    // Comunicazione (Invio Dati)
    /**
     * Invia una parola al server.
     * @param word La parola da inviare.
     */
    public void sendWord(String word) {
        if (serverOut != null && socket != null && !socket.isClosed()) {
            serverOut.println(MSG_WORD + word);
        } else {
            System.err.println("Impossibile inviare la parola: non connesso al server o connessione chiusa.");
        }
    }

    // Gestione Protocollo (Ricezione Dati)
    /**
     * Analizza il messaggio ricevuto dal server e ne gestisce il contenuto.
     * L'esecuzione avviene sul thread di Event Dispatching (SwingUtilities.invokeLater).
     * @param message Il messaggio completo ricevuto dal server.
     */
    private void protocolMessage(String message) {
        if (message == null || message.length() < 3) {
            System.err.println("[CLIENT] Messaggio troppo corto o nullo: " + message);
            return;
        }

        SwingUtilities.invokeLater(() -> {
            String code = message.substring(0, 3);
            String payload = "";

            if (message.length() > 3 && message.charAt(3) == '>') {
                payload = message.substring(4).trim();
            } else if (message.length() > 3) {
                payload = message.substring(3).trim();
            }

            switch (code) {
                case "ACC":
                    System.out.println("[CLIENT] Connessione accettata dal server. Gioco in attesa.");
                    break;

                case "STE": // Stato del turno (State)
                    String[] parts = payload.split(";");
                    if (parts.length >= 2) {
                        String currentPlayer = parts[0];
                        String currentSyllable = parts[1];

                        if (currentPlayer.equals(pName)) {
                             System.out.println(">>> E' il tuo turno! Sillaba da usare: " + currentSyllable + " <<<");
                        } else {
                             System.out.println("Attendi. Turno di: " + currentPlayer + ", Sillaba: " + currentSyllable);
                        }

                        gameStarted = true;
                    } else {
                        System.err.println("[CLIENT ERROR] Formato messaggio STE non valido: " + payload);
                    }
                    break;

                case "YOK": // Parola OK (Yes OK)
                    System.out.println("[CLIENT] Parola accettata. Turno passato.");
                    break;

                case "LOG": // Messaggio generico di log
                    System.out.println("[LOG] " + payload);
                    break;

                case "NOK": // Errore (Not OK)
                    System.err.println("[CLIENT ERROR] " + payload);
                    break;

                case "BOM": // Esplosione bomba
                    String bombVictim = payload;
                    String messageText = bombVictim.equals(pName)
                        ? "!!! LA BOMBA E' ESPLOSA SU DI TE. Attendi notifica penalita. !!!"
                        : "La bomba e' esplosa su " + bombVictim + ".";
                    System.err.println(messageText);
                    break;

                case "PEN": // Carta penalita
                    String penaltySyllable = payload;
                    System.err.println("!!! CARTA PENALITA' RICEVUTA: " + penaltySyllable + " !!!");
                    break;

                case "END": // Fine partita
                    System.out.println("[CLIENT] Partita terminata. Vincitore: " + payload);
                    gameStarted = false;
                    closeConnection();
                    break;

                default:
                    System.out.println("[CLIENT] Messaggio non riconosciuto: " + message);
                    break;
            }
        });
    }
}