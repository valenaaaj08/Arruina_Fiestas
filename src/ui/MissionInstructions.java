package ui;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

public class MissionInstructions {
    private String[] lines;
    private boolean active;
    private boolean confirmed;
    private long startTime;
    private static final long DISPLAY_TIME = 999999000; 
    private int screenWidth;
    private int screenHeight;
    
    public MissionInstructions(int screenWidth, int screenHeight) {
        this.screenWidth = screenWidth;
        this.screenHeight = screenHeight;
        this.active = false;
        this.confirmed = false;
    }
    
    public void show(String[] instructions) {
        this.lines = instructions;
        this.active = true;
        this.confirmed = false;
        this.startTime = System.currentTimeMillis();
    }
    
    public void update() {
        if (active) {
            long elapsed = System.currentTimeMillis() - startTime;
            if (elapsed >= DISPLAY_TIME) {
                active = false;
                confirmed = true;
            }
        }
    }
    
    public boolean isActive() {
        return active;
    }
    
    public boolean isConfirmed() {
        return confirmed;
    }
    
    public void dismiss() {
        active = false;
        confirmed = true;
    }
    
    public void reset() {
        active = false;
        confirmed = false;
    }
    
    public void draw(Graphics g) {
        if (!active || lines == null) return;
        
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        

        float alpha = 1.0f;
        

        g2d.setColor(new Color(0, 0, 0, 240)); 
        g2d.fillRect(0, 0, screenWidth, screenHeight); 
        
        
        int boxHeight = 80 + lines.length * 30;
        int boxY = screenHeight / 2 - boxHeight / 2;
        
        g2d.setColor(new Color(20, 20, 30, 255));
        g2d.fillRect(50, boxY, screenWidth - 100, boxHeight);
        

        g2d.setColor(new Color(255, 215, 0, (int)(255 * alpha)));
        g2d.drawRect(50, boxY, screenWidth - 100, boxHeight);
        g2d.drawRect(52, boxY + 2, screenWidth - 104, boxHeight - 4);
        

        g2d.setFont(new Font("Arial", Font.BOLD, 24));
        g2d.setColor(new Color(255, 215, 0, (int)(255 * alpha)));
        String title = "¡INSTRUCCIONES DE LA MISIÓN!";
        int titleWidth = g2d.getFontMetrics().stringWidth(title);
        g2d.drawString(title, (screenWidth - titleWidth) / 2, boxY + 35);
        

        g2d.setColor(new Color(255, 215, 0, (int)(150 * alpha)));
        g2d.drawLine(70, boxY + 45, screenWidth - 70, boxY + 45);
        

        g2d.setFont(new Font("Arial", Font.PLAIN, 18));
        g2d.setColor(new Color(255, 255, 255, (int)(255 * alpha)));
        int y = boxY + 75;
        for (String line : lines) {
            int lineWidth = g2d.getFontMetrics().stringWidth(line);
            g2d.drawString(line, (screenWidth - lineWidth) / 2, y);
            y += 30;
        }
        

        g2d.setFont(new Font("Arial", Font.ITALIC, 14));
        g2d.setColor(new Color(200, 200, 200, (int)(200 * alpha)));
        String dismissMsg = "Presiona ESPACIO para continuar";
        int dismissWidth = g2d.getFontMetrics().stringWidth(dismissMsg);
        g2d.drawString(dismissMsg, (screenWidth - dismissWidth) / 2, boxY + boxHeight - 15);
    }
}
