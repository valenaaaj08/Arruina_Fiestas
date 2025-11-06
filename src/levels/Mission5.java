package levels;

import entities.Player;
import core.Gamepanel;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Font;
import java.util.Random;

public class Mission5 extends Mission {
    private Gamepanel game;
    private boolean missionActive = false;
    private Random random;
    
    private int mauroX = 300;
    private int mauroY = 250;
    private int mauroWidth = 60;
    private int mauroHeight = 130;
    
    private int mauroVidas = 100;
    private int mauroVidasMax = 100;
    
    private char currentKey = ' ';
    private long keyStartTime = 0;
    private long keyTimeLimit = 2000;
    private boolean waitingForKey = false;
    
    private int keysPressed = 0;
    private int damagePerKey = 5;
    
    private boolean countdownActive = true;
    private long countdownStartTime = 0;
    private int countdownSeconds = 3;
    
    private long startTime = 0;
    private long baseTimeLimit = 60000;
    private long timeLimit = 60000;
    private boolean timeUp = false;
    
    private char[] availableKeys = {'W', 'A', 'S', 'D', 'Q', 'E', 'R', 'F'};
    
    private String feedbackMessage = "";
    private long feedbackTime = 0;
    private Color feedbackColor = Color.WHITE;
    
    public Mission5(Gamepanel game) {
        this.game = game;
        this.random = new Random();
        
        this.timeLimit = core.DifficultyManager.calcularTiempo(baseTimeLimit);
    core.DifficultyManager.Difficulty diff = core.DifficultyManager.getDificultad();
        switch (diff) {
            case FACIL:
                mauroVidasMax = 80;
                keyTimeLimit = 5000;
                break;
            case NORMAL:
                mauroVidasMax = 100;
                keyTimeLimit = 4000;
                break;
            case DIFICIL:
                mauroVidasMax = 120;
                keyTimeLimit = 3500;
                break;
            case EXTREMO:
                mauroVidasMax = 150;
                keyTimeLimit = 3000;
                break;
        }
        mauroVidas = mauroVidasMax;
    }

    @Override
    public void empezar(Player player) {
        System.out.println("[Mission5] Empezar Mission 5 - Batalla de Baile!");
        super.empezar(player);
        
        player.posX = 500;
        player.posY = 250;
        player.setModoMision(false);
        
        game.getCamera().setFixed(true);
        game.getCamera().setPosition(0, 0);
        
        missionActive = true;
        completed = false;
        mauroVidas = mauroVidasMax;
        keysPressed = 0;
        timeUp = false;
        waitingForKey = false;
        
        countdownActive = true;
        countdownStartTime = System.currentTimeMillis();
        
        game.ocultarTodosNPCs();
        game.setMisionActiva(true);
        game.setMisionCompletada(false);
    }

    @Override
    public void terminado(Player player) {
        completed = true;
        missionActive = false;
        
        game.getCamera().setFixed(false);
        
        player.setModoMision(false);
        
        game.setMisionActiva(false);
        game.setMisionCompletada(true);
        
        game.getMissionTracker().completeMission(5, game.getNPCs());
        game.getScoreCalculator().missionCompleted();
        
        game.resetGame();
        super.terminado(player);
    }

    @Override
    public void fallar(Player player) {
        missionActive = false;
        
        game.getCamera().setFixed(false);
        
        player.setModoMision(false);
        
        game.setMisionActiva(false);
        
        game.getMissionTracker().failMission(1);
        game.getScoreCalculator().missionFailed();
        
        if (game.getMissionTracker().isGameOver()) {
            game.gameState = core.Gamestate.GAME_OVER;
        } else {
            game.resetGame();
        }
        
        super.fallar(player);
    }

    public void update() {
        if (!missionActive || completed) return;
        
        long currentTime = System.currentTimeMillis();
        
        if (countdownActive) {
            long elapsed = (currentTime - countdownStartTime) / 1000;
            if (elapsed >= countdownSeconds) {
                countdownActive = false;
                startTime = currentTime;
                generateNewKey();
            }
            return;
        }
        
        long elapsedTime = currentTime - startTime;
        if (elapsedTime >= timeLimit) {
            timeUp = true;
            System.out.println("[Mission5] ¡Tiempo agotado! Mision fallida");
            fallar(game.getPlayer());
            return;
        }
        
        if (waitingForKey) {
            long keyElapsed = currentTime - keyStartTime;
            if (keyElapsed >= keyTimeLimit) {
                System.out.println("[Mission5] ¡Tiempo agotado para presionar la tecla!");
                setFeedback("¡MUY LENTO!", Color.RED);
                fallar(game.getPlayer());
                return;
            }
        }
    }


    private void generateNewKey() {
        currentKey = availableKeys[random.nextInt(availableKeys.length)];
        keyStartTime = System.currentTimeMillis();
        waitingForKey = true;
        System.out.println("[Mission5] Nueva tecla: " + currentKey);
    }


    public void handleKeyPress(char key) {
        if (!missionActive || completed || countdownActive || !waitingForKey) return;
        
        char upperKey = Character.toUpperCase(key);
        
        if (upperKey == currentKey) {
            keysPressed++;
            
            int damage = damagePerKey + (keysPressed / 10);
            damage = core.DifficultyManager.calcularDanio(damage);
            
            mauroVidas -= damage;
            System.out.println("[Mission5] ¡Tecla correcta! Daño: " + damage + " | Vida de Mauro: " + mauroVidas);
            
            setFeedback("¡BIEN! -" + damage + " fuerza", Color.GREEN);
            
            if (mauroVidas <= 0) {
                mauroVidas = 0;
                System.out.println("[Mission5] ¡Le ganaste la pulseada a Mauro!");
                terminado(game.getPlayer());
                return;
            }
            
            generateNewKey();
        } else {
            System.out.println("[Mission5] Tecla incorrecta. Esperaba: " + currentKey + ", presiono: " + upperKey);
            setFeedback("¡TECLA INCORRECTA!", Color.ORANGE);
        }
    }


    private void setFeedback(String message, Color color) {
        feedbackMessage = message;
        feedbackColor = color;
        feedbackTime = System.currentTimeMillis();
    }


    public void drawUI(Graphics2D g2d, int virtualWidth, int virtualHeight) {
        if (!missionActive) return;
        
        g2d.setColor(new Color(0, 0, 0, 80));
        g2d.fillRect(0, 0, virtualWidth, virtualHeight);
        
        if (countdownActive) {
            long currentTime = System.currentTimeMillis();
            long elapsed = (currentTime - countdownStartTime) / 1000;
            int remaining = countdownSeconds - (int)elapsed;
            
            g2d.setColor(Color.WHITE);
            g2d.setFont(new Font("Arial", Font.BOLD, 80));
            String countText = remaining > 0 ? String.valueOf(remaining) : "¡PULSEADA!";
            int textWidth = g2d.getFontMetrics().stringWidth(countText);
            g2d.drawString(countText, virtualWidth / 2 - textWidth / 2, virtualHeight / 2);
            return;
        }
        
        drawMauro(g2d);
        
        if (waitingForKey) {
            drawCurrentKey(g2d, virtualWidth, virtualHeight);
        }
        
        if (waitingForKey) {
            drawKeyTimer(g2d, virtualWidth, virtualHeight);
        }
        
        drawHealthBar(g2d, virtualWidth, virtualHeight);
        drawMissionTimer(g2d, virtualWidth, virtualHeight);
        drawFeedback(g2d, virtualWidth, virtualHeight);
        drawProgressInfo(g2d, virtualWidth, virtualHeight);
    }

    private void drawMauro(Graphics2D g2d) {
        g2d.setColor(new Color(100, 50, 200));
        g2d.fillRect(mauroX, mauroY, mauroWidth, mauroHeight);
        
        g2d.setColor(Color.WHITE);
        g2d.drawRect(mauroX, mauroY, mauroWidth, mauroHeight);
        
        g2d.setFont(new Font("Arial", Font.BOLD, 14));
        String name = "MAURO";
        int nameW = g2d.getFontMetrics().stringWidth(name);
        g2d.drawString(name, mauroX + mauroWidth/2 - nameW/2, mauroY - 5);
    }

    private void drawCurrentKey(Graphics2D g2d, int virtualWidth, int virtualHeight) {
        int boxSize = 90;
        int boxX = virtualWidth / 2 - boxSize / 2;
        int boxY = virtualHeight / 2 - boxSize / 2;
        
        g2d.setColor(new Color(0, 0, 0, 220));
        g2d.fillRoundRect(boxX, boxY, boxSize, boxSize, 12, 12);
        
        g2d.setColor(new Color(255, 215, 0));
        g2d.setStroke(new java.awt.BasicStroke(2));
        g2d.drawRoundRect(boxX, boxY, boxSize, boxSize, 12, 12);
        g2d.setFont(new Font("Arial", Font.BOLD, 10));
        g2d.setColor(new Color(255, 215, 0));
        String title = "PRESIONA";
        int titleWidth = g2d.getFontMetrics().stringWidth(title);
        g2d.drawString(title, virtualWidth / 2 - titleWidth / 2, boxY + 15);
        
        g2d.setFont(new Font("Arial", Font.BOLD, 40));
        g2d.setColor(Color.WHITE);
        String keyText = String.valueOf(currentKey);
        int textWidth = g2d.getFontMetrics().stringWidth(keyText);
        int textHeight = g2d.getFontMetrics().getAscent();
        g2d.drawString(keyText, virtualWidth / 2 - textWidth / 2, boxY + boxSize / 2 + textHeight / 4);
        g2d.setFont(new Font("Arial", Font.PLAIN, 8));
        g2d.setColor(Color.WHITE);
        String instruction = "¡RÁPIDO!";
        int instrW = g2d.getFontMetrics().stringWidth(instruction);
        g2d.drawString(instruction, virtualWidth / 2 - instrW / 2, boxY + boxSize - 6);
    }

    private void drawKeyTimer(Graphics2D g2d, int virtualWidth, int virtualHeight) {
        long currentTime = System.currentTimeMillis();
        long elapsed = currentTime - keyStartTime;
        float progress = 1.0f - ((float)elapsed / keyTimeLimit);
        progress = Math.max(0, Math.min(1, progress));
        
        int barWidth = 200;
        int barHeight = 15;
        int barX = virtualWidth / 2 - barWidth / 2;
        int barY = virtualHeight / 2 - 70;
        
        g2d.setFont(new Font("Arial", Font.BOLD, 8));
        g2d.setColor(Color.WHITE);
        String label = "TIEMPO";
        int labelWidth = g2d.getFontMetrics().stringWidth(label);
        g2d.drawString(label, virtualWidth / 2 - labelWidth / 2, barY - 2);
        
        g2d.setColor(Color.BLACK);
        g2d.fillRect(barX, barY, barWidth, barHeight);
        
        int fillWidth = (int)(barWidth * progress);
        g2d.setColor(new Color(255, 255, 0));
        g2d.fillRect(barX, barY, fillWidth, barHeight);
        g2d.setColor(Color.WHITE);
        g2d.setStroke(new java.awt.BasicStroke(1));
        g2d.drawRect(barX, barY, barWidth, barHeight);
    }

    private void drawHealthBar(Graphics2D g2d, int virtualWidth, int virtualHeight) {
        int barWidth = 200;
        int barHeight = 20;
        int barX = virtualWidth / 2 - barWidth / 2;
        int barY = virtualHeight / 2 + 60;
        
        g2d.setColor(new Color(0, 0, 0, 180));
        g2d.fillRect(barX - 5, barY - 12, barWidth + 10, barHeight + 20);
        
        g2d.setFont(new Font("Arial", Font.BOLD, 8));
        g2d.setColor(Color.WHITE);
        String label = "FUERZA MAURO";
        int labelWidth = g2d.getFontMetrics().stringWidth(label);
        g2d.drawString(label, virtualWidth / 2 - labelWidth / 2, barY - 2);
        
        g2d.setColor(Color.BLACK);
        g2d.fillRect(barX, barY, barWidth, barHeight);
        
        float healthPercent = (float)mauroVidas / mauroVidasMax;
        int healthWidth = (int)(barWidth * healthPercent);
        
        g2d.setColor(new Color(255, 255, 0));
        g2d.fillRect(barX, barY, healthWidth, barHeight);
        
        g2d.setColor(Color.WHITE);
        g2d.setStroke(new java.awt.BasicStroke(1));
        g2d.drawRect(barX, barY, barWidth, barHeight);
        g2d.setFont(new Font("Arial", Font.BOLD, 10));
        g2d.setColor(Color.WHITE);
        String hpText = mauroVidas + "/" + mauroVidasMax;
        int textW = g2d.getFontMetrics().stringWidth(hpText);
        int textH = g2d.getFontMetrics().getAscent();
        g2d.drawString(hpText, virtualWidth / 2 - textW / 2, barY + barHeight / 2 + textH / 3);
    }

    private void drawMissionTimer(Graphics2D g2d, int virtualWidth, int virtualHeight) {
        if (countdownActive) return;
        
        long currentTime = System.currentTimeMillis();
        long elapsed = currentTime - startTime;
        long remaining = timeLimit - elapsed;
        remaining = Math.max(0, remaining);
        
        int seconds = (int)(remaining / 1000);
        
        int panelX = virtualWidth / 2 + 50;
        int panelY = virtualHeight / 2 - 20;
        
        g2d.setColor(new Color(0, 0, 0, 150));
        g2d.fillRect(panelX, panelY, 70, 40);
        
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Arial", Font.BOLD, 8));
        g2d.drawString("TIEMPO", panelX + 5, panelY + 12);
        
        g2d.setFont(new Font("Arial", Font.BOLD, 12));
        String timeText = seconds + "s";
        g2d.drawString(timeText, panelX + 5, panelY + 28);
    }

    private void drawFeedback(Graphics2D g2d, int virtualWidth, int virtualHeight) {
        long currentTime = System.currentTimeMillis();
        long elapsed = currentTime - feedbackTime;
        
        if (elapsed < 1000 && !feedbackMessage.isEmpty()) {
            float alpha = 1.0f - ((float)elapsed / 1000);
            int alphaValue = (int)(255 * alpha);
            
            Color color = new Color(
                feedbackColor.getRed(),
                feedbackColor.getGreen(),
                feedbackColor.getBlue(),
                alphaValue
            );
            
            g2d.setColor(color);
            g2d.setFont(new Font("Arial", Font.BOLD, 16));
            int textW = g2d.getFontMetrics().stringWidth(feedbackMessage);
            g2d.drawString(feedbackMessage, virtualWidth / 2 - textW / 2, virtualHeight / 2 + 100);
        }
    }

    private void drawProgressInfo(Graphics2D g2d, int virtualWidth, int virtualHeight) {
        int panelX = virtualWidth / 2 - 120;
        int panelY = virtualHeight / 2 - 20;
        
        g2d.setColor(new Color(0, 0, 0, 150));
        g2d.fillRect(panelX, panelY, 80, 40);
        
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Arial", Font.BOLD, 8));
        g2d.drawString("PROGRESO", panelX + 5, panelY + 12);
        
        g2d.setFont(new Font("Arial", Font.PLAIN, 8));
        g2d.drawString("Teclas: " + keysPressed, panelX + 5, panelY + 25);
    }

    public boolean isMissionActive() {
        return missionActive;
    }

    public boolean isCountdownActive() {
        return countdownActive;
    }

    public int getRemainingCountdown() {
        long currentTime = System.currentTimeMillis();
        long elapsed = (currentTime - countdownStartTime) / 1000;
        return Math.max(0, countdownSeconds - (int)elapsed);
    }

    public long getRemainingTime() {
        if (countdownActive) return timeLimit;
        long currentTime = System.currentTimeMillis();
        long elapsed = currentTime - startTime;
        return Math.max(0, timeLimit - elapsed);
    }

    public long getTimeLimit() {
        return timeLimit;
    }
}
