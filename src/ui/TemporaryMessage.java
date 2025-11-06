package ui;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;


public class TemporaryMessage {
    private String message;
    private long startTime;
    private long duration;
    private boolean active;
    private Color backgroundColor;
    private Color textColor;
    
    public TemporaryMessage() {
        this.active = false;
    }
    
    public void show(String message, long durationMs) {
        this.message = message;
        this.duration = durationMs;
        this.startTime = System.currentTimeMillis();
        this.active = true;
        
        this.backgroundColor = new Color(0, 0, 0, 220);
        this.textColor = Color.WHITE;
    }
    
    public void update() {
        if (active) {
            long elapsed = System.currentTimeMillis() - startTime;
            if (elapsed >= duration) {
                active = false;
            }
        }
    }
    
    public boolean isActive() {
        return active;
    }
    
    public void draw(Graphics2D g2d, int screenWidth, int screenHeight) {
        if (!active) return;
        
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        
        int width = 500;
        int height = 80;
        int x = (screenWidth - width) / 2;
        int y = screenHeight - 150;
        
        
        long elapsed = System.currentTimeMillis() - startTime;
        float alpha = 1.0f;
        if (elapsed > duration - 500) {
            alpha = (duration - elapsed) / 500f;
        }
        
        alpha = Math.max(0.0f, Math.min(1.0f, alpha));
        
        
        Color bgColor = new Color(
            backgroundColor.getRed(),
            backgroundColor.getGreen(),
            backgroundColor.getBlue(),
            (int)(backgroundColor.getAlpha() * alpha)
        );
        g2d.setColor(bgColor);
        g2d.fillRoundRect(x, y, width, height, 15, 15);
        
        
    g2d.setColor(new Color(200, 30, 30, (int)(255 * alpha)));
    g2d.drawRoundRect(x, y, width, height, 15, 15);
    g2d.drawRoundRect(x + 2, y + 2, width - 4, height - 4, 13, 13);


    g2d.setFont(new Font("Arial", Font.BOLD, 32));
    g2d.setColor(new Color(255, 255, 255, (int)(255 * alpha)));
    g2d.drawString("!", x + 15, y + 45);
        
        
        g2d.setFont(new Font("Arial", Font.BOLD, 18));
        g2d.setColor(new Color(textColor.getRed(), textColor.getGreen(), textColor.getBlue(), (int)(255 * alpha)));
        
        
        String[] lines = wrapText(message, 40);
        int lineY = y + 30;
        for (String line : lines) {
            g2d.drawString(line, x + 60, lineY);
            lineY += 25;
        }
    }
    
    private String[] wrapText(String text, int maxLength) {
        if (text.length() <= maxLength) {
            return new String[]{text};
        }
        
        
        String[] words = text.split(" ");
        StringBuilder line1 = new StringBuilder();
        StringBuilder line2 = new StringBuilder();
        boolean firstLine = true;
        
        for (String word : words) {
            if (firstLine && (line1.length() + word.length() + 1) <= maxLength) {
                if (line1.length() > 0) line1.append(" ");
                line1.append(word);
            } else {
                firstLine = false;
                if (line2.length() > 0) line2.append(" ");
                line2.append(word);
            }
        }
        
        return new String[]{line1.toString(), line2.toString()};
    }
}
