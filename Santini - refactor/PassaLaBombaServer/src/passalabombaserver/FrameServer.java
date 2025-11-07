
package passalabombaserver;
import javax.swing.JOptionPane;

public class FrameServer extends javax.swing.JFrame {

    private static final int port = 3333;
    GameOperativeCenter goc;
    
    public FrameServer() {
        initComponents();
        setTitle("Passa la Bomba - Server");
        setSize(500, 300); 
        setLocationRelativeTo(null);
        atxPlayers.setEditable(false); 

        goc = new GameOperativeCenter(port, atxPlayers, lblState); 
        
        btnStartGame.setEnabled(false); 
        System.out.println("[FrameServer] Interfaccia utente pronta."); 
    }
    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        btnStartGame = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        atxPlayers = new javax.swing.JTextArea();
        btnStartServer = new javax.swing.JButton();
        lblState = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        getContentPane().setLayout(null);

        btnStartGame.setText("Avvia Partita");
        btnStartGame.setActionCommand("Avvia");
        btnStartGame.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnStartGameActionPerformed(evt);
            }
        });
        getContentPane().add(btnStartGame);
        btnStartGame.setBounds(170, 230, 150, 23);

        atxPlayers.setColumns(20);
        atxPlayers.setRows(5);
        jScrollPane1.setViewportView(atxPlayers);

        getContentPane().add(jScrollPane1);
        jScrollPane1.setBounds(60, 90, 380, 120);

        btnStartServer.setText("Avvia Server");
        btnStartServer.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnStartServerActionPerformed(evt);
            }
        });
        getContentPane().add(btnStartServer);
        btnStartServer.setBounds(60, 30, 370, 23);

        lblState.setText("---");
        getContentPane().add(lblState);
        lblState.setBounds(60, 280, 380, 30);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnStartGameActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnStartGameActionPerformed
        goc.setMaxS(Integer.parseInt(JOptionPane.showInputDialog("Quante sillabe saranno estratte?")));
        goc.avviaPartita();
    }//GEN-LAST:event_btnStartGameActionPerformed

    private void btnStartServerActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnStartServerActionPerformed
            goc.avviaServer();
            btnStartServer.setEnabled(false); 
            btnStartGame.setEnabled(true);   
            
    }//GEN-LAST:event_btnStartServerActionPerformed

    

    

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JTextArea atxPlayers;
    private javax.swing.JButton btnStartGame;
    private javax.swing.JButton btnStartServer;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblState;
    // End of variables declaration//GEN-END:variables
}
