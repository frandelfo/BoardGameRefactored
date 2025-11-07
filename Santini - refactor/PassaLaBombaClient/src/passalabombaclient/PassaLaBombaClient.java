package passalabombaclient;

import java.util.Scanner;

public class PassaLaBombaClient {

    //=========================================================
    // SEZIONE: Metodo Principale (Entry Point)
    //=========================================================

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        GameInteract gameInteract = null;

        try {
            // 1. Fase di Inizializzazione e Connessione
            String nickname = initializeClient(scanner);
            if (nickname == null) return;

            gameInteract = new GameInteract(nickname);
            connectAndAwaitStart(gameInteract, nickname);

            // 2. Ciclo Principale di Input dalla Console
            runInputLoop(scanner, nickname, gameInteract);

        } catch (Exception e) {
            System.err.println("Errore fatale del client: " + e.getMessage());
        } finally {
            // 3. Cleanup e Uscita
            cleanupAndExit(gameInteract, scanner);
        }
    }

    //----------------------------------------
    // SEZIONE: Metodi di Supporto per il Main
    //----------------------------------------

    /**
     * Richiede il nickname all'utente.
     * @param scanner Lo Scanner per l'input da console.
     * @return Il nickname inserito o null se non valido.
     */
    private static String initializeClient(Scanner scanner) {
        System.out.println("--- Client 'Passa La Bomba' ---");
        System.out.print("[GAME] Inserisci il tuo nickname: ");
        String nickname = scanner.nextLine().trim();

        if (nickname.isEmpty()) {
            System.err.println("Nickname non valido. Uscita.");
            scanner.close();
            return null;
        }
        return nickname;
    }

    /**
     * Avvia la connessione al server e attende un breve periodo.
     * @param gameInteract L'istanza di GameInteract.
     * @param nickname Il nickname del giocatore.
     */
    private static void connectAndAwaitStart(GameInteract gameInteract, String nickname) {
        gameInteract.connectToServer(nickname);

        // Attesa per dare tempo al thread di connessione di stabilirsi
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        System.out.println("----------------------------------------");
        System.out.println("[INFO] Connessione avviata. In attesa di accettazione dal server...");
        System.out.println("Scrivi una parola e premi Invio quando e' il tuo turno.");
        System.out.println("Digita 'QUIT' per disconnetterti.");
        System.out.println("----------------------------------------");
    }

    /**
     * Ciclo principale per la gestione dell'input da console.
     * Invia la parola al server tramite GameInteract.
     * @param scanner Lo Scanner per l'input da console.
     * @param nickname Il nickname del giocatore (per il prompt).
     * @param gameInteract L'istanza di GameInteract per l'invio dei dati.
     */
    private static void runInputLoop(Scanner scanner, String nickname, GameInteract gameInteract) {
        // Il ciclo continua fino a quando l'utente non digita 'QUIT' o c'e' un errore
        while (true) {
            System.out.print(nickname + " > ");

            if (!scanner.hasNextLine()) {
                break;
            }

            String input = scanner.nextLine();

            if (input == null || input.trim().equalsIgnoreCase("QUIT")) {
                break;
            }

            String wordToSend = input.trim();
            if (!wordToSend.isEmpty()) {
                gameInteract.sendWord(wordToSend);
            }
        }
    }

    /**
     * Chiude la connessione e lo Scanner prima di uscire.
     * @param gameInteract L'istanza di GameInteract.
     * @param scanner Lo Scanner per l'input da console.
     */
    private static void cleanupAndExit(GameInteract gameInteract, Scanner scanner) {
        System.out.println("\nDisconnessione dal server in corso...");
        if (gameInteract != null) {
            gameInteract.closeConnection();
        }
        if (scanner != null) {
            scanner.close();
        }
        System.out.println("[INFO] Client Console chiuso.");
    }
}