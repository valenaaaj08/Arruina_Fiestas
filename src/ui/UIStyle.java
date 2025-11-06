package ui;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

public class UIStyle {
    public static final Color BACKGROUND_DARK = new Color(15, 15, 25);
    public static final Color PRIMARY_COLOR = new Color(0, 255, 255);
    public static final Color SECONDARY_COLOR = new Color(255, 0, 255);
    public static final Color HIGHLIGHT_COLOR = new Color(255, 255, 0);
    public static final Color TEXT_COLOR = new Color(200, 200, 255);
    public static final Color DIALOG_BACKGROUND = new Color(20, 20, 40, 240);
    
    public static final Font TITLE_FONT = new Font("Monospaced", Font.BOLD, 48);
    public static final Font SUBTITLE_FONT = new Font("Monospaced", Font.BOLD, 24);
    public static final Font TEXT_FONT = new Font("Monospaced", Font.PLAIN, 16);
    public static final Font DIALOG_FONT = new Font("Monospaced", Font.PLAIN, 18);
    
    public static final int BUTTON_RADIUS = 15;
    public static final Color BUTTON_HOVER = new Color(100, 50, 100);
    public static final Color BUTTON_BORDER = new Color(150, 150, 180);
    
    public static final Color COLOR_BACKGROUND_OVERLAY = new Color(0, 0, 0, 180);
    public static final Color COLOR_BORDER_GOLD = new Color(255, 215, 0);
    public static final Color COLOR_BORDER_GOLD_DIM = new Color(255, 215, 0, 150);
    public static final Color COLOR_TEXT_WHITE = new Color(255, 255, 255);
    public static final Color COLOR_TEXT_GRAY = new Color(200, 200, 200);
    public static final Color COLOR_HOVER_GOLD = new Color(255, 215, 0);
    public static final Color COLOR_BUTTON_HOVER_BG = new Color(255, 215, 0, 50);
    
    public static final Font FONT_TITLE_LARGE = new Font("Arial", Font.BOLD, 32);
    public static final Font FONT_TITLE = new Font("Arial", Font.BOLD, 24);
    public static final Font FONT_BUTTON = new Font("Arial", Font.PLAIN, 20);
    public static final Font FONT_SMALL = new Font("Arial", Font.ITALIC, 14);
    public static final Font FONT_TEXT2 = new Font("Arial", Font.PLAIN, 18);
    
    
    public static int getPulseEffect(long time, int amplitude) {
        return (int)(amplitude * Math.sin(time * 0.003));
    }
    
    
    public static Color getBlinkingColor(Color base, long time, int speed) {
        int alpha = (int)(128 + 127 * Math.sin(time * 0.001 * speed));
        return new Color(base.getRed(), base.getGreen(), base.getBlue(), alpha);
    }
    
    
    public static void drawScanlines(Graphics2D g2d, int width, int height) {
        g2d.setColor(new Color(0, 0, 0, 30));
        for (int y = 0; y < height; y += 2) {
            g2d.drawLine(0, y, width, y);
        }
    }
    
    
    public static void drawGlitchRect(Graphics2D g2d, int x, int y, int width, int height, long time) {
        if (Math.random() < 0.1) {
            int offset = (int)(Math.random() * 10) - 5;
            g2d.setColor(new Color(255, 0, 0, 100));
            g2d.fillRect(x + offset, y, width, height);
            g2d.setColor(new Color(0, 255, 0, 100));
            g2d.fillRect(x - offset, y, width, height);
        }
    }
    
    
    public static void drawPixelBorder(Graphics2D g2d, int x, int y, int width, int height, Color color) {
        g2d.setColor(color);
        
        int cornerSize = 3;
        
        g2d.fillRect(x + cornerSize, y, width - cornerSize * 2, 2);
        
        g2d.fillRect(x + cornerSize, y + height - 2, width - cornerSize * 2, 2);
        
        g2d.fillRect(x, y + cornerSize, 2, height - cornerSize * 2);
        
        g2d.fillRect(x + width - 2, y + cornerSize, 2, height - cornerSize * 2);

        g2d.fillRect(x + 2, y + 2, 2, 2);
        g2d.fillRect(x + width - 4, y + 2, 2, 2);
        g2d.fillRect(x + 2, y + height - 4, 2, 2);
        g2d.fillRect(x + width - 4, y + height - 4, 2, 2);
    }


    public static void drawInstructionBox(Graphics2D g2d, int x, int y, int width, int height) {
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        
        g2d.setColor(COLOR_BACKGROUND_OVERLAY);
        g2d.fillRect(x, y, width, height);
        
        
        g2d.setColor(COLOR_BORDER_GOLD);
        g2d.drawRect(x, y, width, height);
        g2d.drawRect(x + 2, y + 2, width - 4, height - 4);
    }


    public static void drawInstructionButton(Graphics2D g2d, String text, int x, int y, int width, int height, boolean hover) {
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        
        if (hover) {
            g2d.setColor(COLOR_BUTTON_HOVER_BG);
            g2d.fillRect(x + 2, y + 2, width - 4, height - 4);
        }
        
        
        g2d.setColor(COLOR_BORDER_GOLD);
        g2d.drawRect(x, y, width, height);
        g2d.drawRect(x + 2, y + 2, width - 4, height - 4);
        

        g2d.setFont(FONT_BUTTON);
        int textWidth = g2d.getFontMetrics().stringWidth(text);
        int textHeight = g2d.getFontMetrics().getAscent();
        g2d.setColor(COLOR_TEXT_WHITE);
        g2d.drawString(text, x + (width - textWidth) / 2, y + (height + textHeight) / 2 - 2);
    }


    public static void drawInstructionTitle(Graphics2D g2d, String text, int centerX, int y) {
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setFont(FONT_TITLE);
        g2d.setColor(COLOR_BORDER_GOLD);
        int textWidth = g2d.getFontMetrics().stringWidth(text);
        g2d.drawString(text, centerX - textWidth / 2, y);
    }
    
    
    public static void drawInstructionTitleLarge(Graphics2D g2d, String text, int centerX, int y) {
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setFont(FONT_TITLE_LARGE);
        g2d.setColor(COLOR_BORDER_GOLD);
        int textWidth = g2d.getFontMetrics().stringWidth(text);
        g2d.drawString(text, centerX - textWidth / 2, y);
    }


    public static void drawSeparatorLine(Graphics2D g2d, int x1, int y, int x2) {
        g2d.setColor(COLOR_BORDER_GOLD_DIM);
        g2d.drawLine(x1, y, x2, y);
    }
    
    
    public static void drawCenteredText(Graphics2D g2d, String text, int centerX, int y, Font font, Color color) {
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setFont(font);
        g2d.setColor(color);
        int textWidth = g2d.getFontMetrics().stringWidth(text);
        g2d.drawString(text, centerX - textWidth / 2, y);
    }
}
