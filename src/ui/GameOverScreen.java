package ui;

import java.awt.*;
import java.awt.geom.Rectangle2D;

public class GameOverScreen {
    
    private Color backgroundColor = new Color(0, 0, 0, 220); 
    private Color titleColor = new Color(220, 20, 20); 
    private Color textColor = Color.WHITE;
    private Color buttonColor = new Color(60, 60, 60);
    private Color buttonHoverColor = new Color(100, 100, 100);
    
    private Rectangle menuButton;
    private boolean isHoveringMenu = false;
    
    private int failures;
    private String scoreBreakdown = "";
    private boolean isVisible = false;
    
    public GameOverScreen() {
    }
    
    public void setFailures(int failures) {
        this.failures = failures;
    }
    
    public void show(String scoreBreakdown) {
        this.scoreBreakdown = scoreBreakdown;
        this.isVisible = true;
    }
    
    public boolean isVisible() {
        return isVisible;
    }
    
    public void draw(Graphics2D g2d, int screenWidth, int screenHeight) {

        g2d.setColor(UIStyle.COLOR_BACKGROUND_OVERLAY);
        g2d.fillRect(0, 0, screenWidth, screenHeight);

        int boxW = Math.min(700, screenWidth - 120);
        int boxH = Math.min(500, screenHeight - 100);
        int boxX = screenWidth / 2 - boxW / 2;
        int boxY = screenHeight / 2 - boxH / 2;

        UIStyle.drawInstructionBox(g2d, boxX, boxY, boxW, boxH);


        UIStyle.drawInstructionTitleLarge(g2d, "GAME OVER", screenWidth / 2, boxY + 64);


        g2d.setFont(UIStyle.FONT_TEXT2);
        g2d.setColor(UIStyle.COLOR_TEXT_WHITE);
        String[] lines = scoreBreakdown.split("\n");
        int lineHeight = g2d.getFontMetrics().getHeight() + 5; 
        int startY = boxY + 110; 
        for (int i = 0; i < lines.length; i++) {
            UIStyle.drawCenteredText(g2d, lines[i], screenWidth / 2, startY + i * lineHeight, UIStyle.FONT_TEXT2, UIStyle.COLOR_TEXT_WHITE);
        }


        int buttonWidth = 300;
        int buttonHeight = 56;
        int buttonX = screenWidth / 2 - buttonWidth / 2;
        int buttonY = boxY + boxH - buttonHeight - 45; 

        menuButton = new Rectangle(buttonX, buttonY, buttonWidth, buttonHeight);
        UIStyle.drawInstructionButton(g2d, "Volver al Menú", buttonX, buttonY, buttonWidth, buttonHeight, isHoveringMenu);
    }
    
    public void updateMousePosition(int mouseX, int mouseY) {
        if (menuButton != null) {
            isHoveringMenu = menuButton.contains(mouseX, mouseY);
        }
    }
    
    public boolean isMenuButtonClicked(int mouseX, int mouseY) {
        return menuButton != null && menuButton.contains(mouseX, mouseY);
    }
}
