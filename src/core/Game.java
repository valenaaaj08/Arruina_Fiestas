package core;
import java.awt.GraphicsDevice;
import java.awt.GraphicsEnvironment;
import java.io.IOException;
import javax.swing.JFrame;
import music.BackgroundMusic;
import ui.Drawmenu;

public class Game {
    private static JFrame ventana;
    private static Gamepanel panelJuego;
    private static boolean pantallaCompleta = false;

    public static JFrame getVentana() {
        return ventana;
    }

    public static Gamepanel getPanelJuego() {
        return panelJuego;
    }

    public static boolean esPantallaCompleta() {
        return pantallaCompleta;
    }

    public static void setPantallaCompleta(boolean pantallaCompleta) {
        javax.swing.SwingUtilities.invokeLater(() -> {
            try {
                java.awt.GraphicsEnvironment ge = java.awt.GraphicsEnvironment.getLocalGraphicsEnvironment();
                java.awt.GraphicsDevice gd = ge.getDefaultScreenDevice();
                
                java.awt.Component content = null;
                if (ventana.getContentPane().getComponentCount() > 0) {
                    content = ventana.getContentPane().getComponent(0);
                    ventana.getContentPane().removeAll();
                }

                ventana.setVisible(false);
                ventana.dispose();

                ventana.setUndecorated(pantallaCompleta);

                if (pantallaCompleta) {
                    java.awt.Dimension screenSize = java.awt.Toolkit.getDefaultToolkit().getScreenSize();
                    
                    ventana.setBounds(0, 0, screenSize.width, screenSize.height);
                    
                    if (content instanceof Gamepanel) {
                        content.setPreferredSize(screenSize);
                        content.setSize(screenSize.width, screenSize.height);
                    }
                }

                if (pantallaCompleta) {
                    try {
                        gd.setFullScreenWindow(ventana);
                        ventana.setVisible(true);
                    } catch (Exception ex) {
                        ventana.setExtendedState(JFrame.MAXIMIZED_BOTH);
                        ventana.setVisible(true);
                    }
                } 
                else { 
                    try {
                        gd.setFullScreenWindow(null);
                    } catch (Exception ex) {
                    }
                    
                    ventana.setVisible(true);

                    try {
                        int w = Drawmenu.getCurrentResolutionWidth();
                        int h = Drawmenu.getCurrentResolutionHeight();
                        ventana.setExtendedState(JFrame.NORMAL);
                        ventana.setSize(w, h);
                        ventana.setPreferredSize(new java.awt.Dimension(w, h));
                    } catch (Exception ex) {
                        ventana.setExtendedState(JFrame.NORMAL);
                    }
                    ventana.setLocationRelativeTo(null);
                }

                if (content != null) {
                    ventana.getContentPane().add(content);
                }
                ventana.validate();
                ventana.repaint();
                Game.pantallaCompleta = pantallaCompleta;

                if (panelJuego != null) panelJuego.requestFocusInWindow();
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    public static void blackBars(boolean enableDecorations) {
        javax.swing.SwingUtilities.invokeLater(() -> {
            try {
                java.awt.Component content = null;
                if (ventana.getContentPane().getComponentCount() > 0) {
                    content = ventana.getContentPane().getComponent(0);
                    ventana.getContentPane().removeAll();
                }

                ventana.setVisible(false);
                ventana.dispose();

                ventana.setUndecorated(!enableDecorations);

                if (pantallaCompleta) {
                    try {
                        java.awt.GraphicsEnvironment ge = java.awt.GraphicsEnvironment.getLocalGraphicsEnvironment();
                        java.awt.GraphicsDevice gd = ge.getDefaultScreenDevice();
                        gd.setFullScreenWindow(ventana);
                    } catch (Exception ex) {
                        ventana.setExtendedState(JFrame.MAXIMIZED_BOTH);
                    }
                } 
                else {
                    ventana.setVisible(true);
                    ventana.setExtendedState(JFrame.NORMAL);
                    try {
                        int w = Drawmenu.getCurrentResolutionWidth();
                        int h = Drawmenu.getCurrentResolutionHeight();
                        ventana.setSize(w, h);
                        ventana.setPreferredSize(new java.awt.Dimension(w, h));
                    } catch (Exception ex) {
                    }
                    ventana.setLocationRelativeTo(null);
                }

                if (content != null) {
                    ventana.getContentPane().add(content);
                }
                ventana.validate();
                ventana.repaint();
                if (panelJuego != null) panelJuego.requestFocusInWindow();
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }
    
    public static void main(String[] args) throws IOException {
    ventana = new JFrame("Arruina Fiestas");
    ventana.setUndecorated(true);
        ventana.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); 
        ventana.setResizable(true);     
        ventana.setLocationRelativeTo(null);
        
    panelJuego = new Gamepanel();
    ventana.add(panelJuego);
    ventana.pack();

        try {
            GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
            GraphicsDevice gd = ge.getDefaultScreenDevice();
            gd.setFullScreenWindow(ventana);
            ventana.setVisible(true);
        } catch (Exception e) {
            ventana.setExtendedState(JFrame.MAXIMIZED_BOTH);
            ventana.setVisible(true);
        }

        panelJuego.requestFocusInWindow();

        BackgroundMusic.init();
        BackgroundMusic.setVolumeLevel(5);
        BackgroundMusic.playLoop();

        Gameloop loop = new Gameloop(panelJuego);
        loop.start();
    }
}