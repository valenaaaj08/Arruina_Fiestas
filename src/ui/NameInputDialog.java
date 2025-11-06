package ui;

import java.awt.*;
import java.awt.event.KeyEvent;

public class NameInputDialog {
    private boolean active = false;
    private String playerName = "";
    private int maxLength = 15;
    private String title = "INGRESA TU NOMBRE";
    private String subtitle = "";
    private Runnable onConfirm;
    
    private Color backgroundColor = new Color(0, 0, 0, 220);
    private Color borderColor = new Color(255, 215, 0);
    private Color textColor = Color.WHITE;
    private Color inputBoxColor = new Color(50, 50, 50);
    private Color cursorColor = new Color(255, 215, 0);
    
    private long lastBlinkTime = 0;
    private boolean cursorVisible = true;
    
    public void show(String subtitle, Runnable onConfirm) {
        this.subtitle = subtitle;
        this.onConfirm = onConfirm;
        this.playerName = "";
        this.active = true;
        this.lastBlinkTime = System.currentTimeMillis();
    }
    
    public void hide() {
        this.active = false;
    }
    
    public boolean isActive() {
        return active;
    }
    
    public String getPlayerName() {
        return playerName;
    }
    
    public void handleKeyTyped(char c) {
        if (!active) return;
        
        if (Character.isLetterOrDigit(c) || c == ' ') {
            if (playerName.length() < maxLength) {
                playerName += c;
            }
        }
    }
    
    public void handleKeyPressed(int keyCode) {
        if (!active) return;
        
        if (keyCode == KeyEvent.VK_BACK_SPACE) {
            if (playerName.length() > 0) {
                playerName = playerName.substring(0, playerName.length() - 1);
            }
        } else if (keyCode == KeyEvent.VK_ENTER) {
            if (playerName.trim().length() > 0) {
                if (onConfirm != null) {
                    onConfirm.run();
                }
                hide();
            }
        } else if (keyCode == KeyEvent.VK_ESCAPE) {
            playerName = "Anónimo";
            if (onConfirm != null) {
                onConfirm.run();
            }
            hide();
        }
    }
    
    public void update() {
        if (!active) return;
        
        long currentTime = System.currentTimeMillis();
        if (currentTime - lastBlinkTime > 500) {
            cursorVisible = !cursorVisible;
            lastBlinkTime = currentTime;
        }
    }
    
    public void draw(Graphics2D g2d, int screenWidth, int screenHeight) {
        if (!active) return;
        
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, 
                            RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        
        g2d.setColor(backgroundColor);
        g2d.fillRect(0, 0, screenWidth, screenHeight);
        
        int boxWidth = 500;
        int boxHeight = 250;
        int boxX = (screenWidth - boxWidth) / 2;
        int boxY = (screenHeight - boxHeight) / 2;
        
        g2d.setColor(new Color(30, 30, 30));
        g2d.fillRoundRect(boxX, boxY, boxWidth, boxHeight, 20, 20);
        
        
        g2d.setColor(borderColor);
        g2d.setStroke(new BasicStroke(3));
        g2d.drawRoundRect(boxX, boxY, boxWidth, boxHeight, 20, 20);
        
        Font titleFont = new Font("Arial", Font.BOLD, 28);
        g2d.setFont(titleFont);
        g2d.setColor(borderColor);
        FontMetrics titleMetrics = g2d.getFontMetrics();
        int titleWidth = titleMetrics.stringWidth(title);
        g2d.drawString(title, boxX + (boxWidth - titleWidth) / 2, boxY + 50);
        
        if (!subtitle.isEmpty()) {
            Font subtitleFont = new Font("Arial", Font.PLAIN, 16);
            g2d.setFont(subtitleFont);
            g2d.setColor(textColor);
            FontMetrics subtitleMetrics = g2d.getFontMetrics();
            int subtitleWidth = subtitleMetrics.stringWidth(subtitle);
            g2d.drawString(subtitle, boxX + (boxWidth - subtitleWidth) / 2, boxY + 80);
        }
        
        int inputWidth = 400;
        int inputHeight = 50;
        int inputX = boxX + (boxWidth - inputWidth) / 2;
        int inputY = boxY + 110;
        
        g2d.setColor(inputBoxColor);
        g2d.fillRoundRect(inputX, inputY, inputWidth, inputHeight, 10, 10);
        g2d.setColor(borderColor);
        g2d.drawRoundRect(inputX, inputY, inputWidth, inputHeight, 10, 10);
        
        Font nameFont = new Font("Arial", Font.BOLD, 24);
        g2d.setFont(nameFont);
        g2d.setColor(textColor);
        
        String displayText = playerName.isEmpty() ? "" : playerName;
        int textY = inputY + (inputHeight + g2d.getFontMetrics().getAscent()) / 2 - 5;
        g2d.drawString(displayText, inputX + 15, textY);
        
        if (cursorVisible) {
            int textWidth = g2d.getFontMetrics().stringWidth(displayText);
            int cursorX = inputX + 15 + textWidth;
            g2d.setColor(cursorColor);
            g2d.setStroke(new BasicStroke(2));
            g2d.drawLine(cursorX, inputY + 10, cursorX, inputY + inputHeight - 10);
        }
        
        Font instructionFont = new Font("Arial", Font.ITALIC, 14);
        g2d.setFont(instructionFont);
        g2d.setColor(new Color(200, 200, 200));
        String instruction = "Presiona ENTER para confirmar o ESC para usar 'Anonimo'";
        FontMetrics instructionMetrics = g2d.getFontMetrics();
        int instructionWidth = instructionMetrics.stringWidth(instruction);
        g2d.drawString(instruction, boxX + (boxWidth - instructionWidth) / 2, boxY + boxHeight - 30);
    }
}
