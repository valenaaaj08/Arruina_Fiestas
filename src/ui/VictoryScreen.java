package ui;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;

public class VictoryScreen {
    private int score;
    private String playerName;
    private long completionTime;
    private int missionsCompleted;
    
    public static Rectangle btnMenu;
    public static boolean hoverMenu = false;
    
    public VictoryScreen() {
        
        int btnW = 200;
        int btnH = 60;
        btnMenu = new Rectangle((core.Gamepanel.VIRTUAL_WIDTH - btnW) / 2, 
                                core.Gamepanel.VIRTUAL_HEIGHT - 120, 
                                btnW, btnH);
    }
    
    public void setGameData(int score, String playerName, long completionTime, int missionsCompleted) {
        this.score = score;
        this.playerName = playerName;
        this.completionTime = completionTime;
        this.missionsCompleted = missionsCompleted;
    }
    
    public void draw(Graphics2D g2d, int width, int height) {
        
        g2d.setColor(UIStyle.BACKGROUND_DARK);
        g2d.fillRect(0, 0, width, height);
        UIStyle.drawScanlines(g2d, width, height);
        
        
        int boxW = Math.min(700, width - 120);
        int boxH = Math.min(500, height - 100);
        int boxX = (width - boxW) / 2;
        int boxY = (height - boxH) / 2;
        UIStyle.drawInstructionBox(g2d, boxX, boxY, boxW, boxH);
        
        
        long time = System.currentTimeMillis();
        int titleY = boxY + 70;
        
        
        Color goldGlow = new Color(255, 215, 0, (int)(128 + 127 * Math.sin(time / 300.0)));
        g2d.setColor(goldGlow);
        g2d.setFont(UIStyle.FONT_TITLE_LARGE.deriveFont(48f));
        String title = "¡VICTORIA!";
        int titleW = g2d.getFontMetrics().stringWidth(title);
        
        g2d.drawString(title, width / 2 - titleW / 2 + 3, titleY + 3);
        
        
        g2d.setColor(UIStyle.COLOR_BORDER_GOLD);
        g2d.drawString(title, width / 2 - titleW / 2, titleY);
        
        
        g2d.setFont(UIStyle.FONT_TEXT2);
        g2d.setColor(new Color(150, 150, 170));
        String subtitle = "¡Has arruinado la fiesta exitosamente!";
        int subW = g2d.getFontMetrics().stringWidth(subtitle);
        g2d.drawString(subtitle, width / 2 - subW / 2, titleY + 40);
        
        
        int infoY = titleY + 90;
        int lineHeight = 30;
        g2d.setFont(UIStyle.FONT_TEXT2);
        g2d.setColor(UIStyle.COLOR_TEXT_WHITE);
        
        
        g2d.setColor(UIStyle.COLOR_BORDER_GOLD);
        String nameText = "Jugador: " + (playerName != null && !playerName.isEmpty() ? playerName : "Anónimo");
        int nameW = g2d.getFontMetrics().stringWidth(nameText);
        g2d.drawString(nameText, width / 2 - nameW / 2, infoY);
        
        
        g2d.setColor(UIStyle.COLOR_TEXT_WHITE);
        String missionsText = "Misiones completadas: " + missionsCompleted + "/5";
        int missionsW = g2d.getFontMetrics().stringWidth(missionsText);
        g2d.drawString(missionsText, width / 2 - missionsW / 2, infoY + lineHeight);
        
        
        long timeInSeconds = completionTime / 1000;
        int minutes = (int) (timeInSeconds / 60);
        int seconds = (int) (timeInSeconds % 60);
        String timeText = String.format("Tiempo total: %02d:%02d", minutes, seconds);
        int timeW = g2d.getFontMetrics().stringWidth(timeText);
        g2d.drawString(timeText, width / 2 - timeW / 2, infoY + lineHeight * 2);
        
        
    core.DifficultyManager.Difficulty diff = core.DifficultyManager.getDificultad();
        String diffText = "Dificultad: " + diff.getNombre() + " (x" + String.format("%.1f", diff.getBonusPuntos()) + ")";
        int diffW = g2d.getFontMetrics().stringWidth(diffText);
        Color diffColor;
        switch (diff) {
            case FACIL:
                diffColor = new Color(100, 200, 100);
                break;
            case NORMAL:
                diffColor = new Color(100, 150, 255);
                break;
            case DIFICIL:
                diffColor = new Color(255, 150, 50);
                break;
            case EXTREMO:
                diffColor = new Color(255, 50, 50);
                break;
            default:
                diffColor = Color.WHITE;
        }
        g2d.setColor(diffColor);
        g2d.drawString(diffText, width / 2 - diffW / 2, infoY + lineHeight * 3);
        
        
        g2d.setFont(UIStyle.FONT_TITLE_LARGE.deriveFont(42f));
        g2d.setColor(UIStyle.COLOR_BORDER_GOLD);
        String scoreText = "PUNTUACIÓN: " + score;
        int scoreW = g2d.getFontMetrics().stringWidth(scoreText);
        int scoreY = infoY + lineHeight * 4 + 20;
        
        
        g2d.setColor(new Color(0, 0, 0, 180));
        g2d.drawString(scoreText, width / 2 - scoreW / 2 + 2, scoreY + 2);
        
        
        Color scoreGlow = new Color(255, 215, 0, (int)(200 + 55 * Math.sin(time / 200.0)));
        g2d.setColor(scoreGlow);
        g2d.drawString(scoreText, width / 2 - scoreW / 2, scoreY);
        
        
        g2d.setFont(UIStyle.FONT_SMALL);
        g2d.setColor(new Color(200, 200, 210));
        String motivText = getMotivationalMessage(score);
        int motivW = g2d.getFontMetrics().stringWidth(motivText);
        g2d.drawString(motivText, width / 2 - motivW / 2, scoreY + 35);
        
        
        UIStyle.drawInstructionButton(g2d, "VOLVER AL MENÚ", 
                                     btnMenu.x, btnMenu.y, 
                                     btnMenu.width, btnMenu.height, 
                                     hoverMenu);
    }
    
    private String getMotivationalMessage(int score) {
        if (score >= 10000) {
            return "¡LEYENDA DE LAS FIESTAS ARRUINADAS!";
        } else if (score >= 7000) {
            return "¡Excelente trabajo destruyendo la fiesta!";
        } else if (score >= 5000) {
            return "¡Buen trabajo arruinando la diversión!";
        } else if (score >= 3000) {
            return "La fiesta quedó bastante arruinada";
        } else {
            return "Completaste el juego, ¡pero puedes hacerlo mejor!";
        }
    }
    
    public boolean isMenuButtonClicked(int x, int y) {
        return btnMenu != null && btnMenu.contains(x, y);
    }
    
    public void updateMousePosition(int x, int y) {
        hoverMenu = btnMenu != null && btnMenu.contains(x, y);
    }
}
