package ui;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.util.List;

import core.Gamepanel;
import utils.RankingManager;
import utils.RankingManager.RankingEntry;

public class RankingScreen {
    
    public static Rectangle btnVolver;
    public static boolean hoverVolver = false;
    
    public RankingScreen() {
        int btnWidth = 200, btnHeight = 60;
        btnVolver = new Rectangle((Gamepanel.VIRTUAL_WIDTH - btnWidth) / 2, 
                                   Gamepanel.VIRTUAL_HEIGHT - 100, 
                                   btnWidth, btnHeight);
    }
    
    public void draw(Graphics2D g2d, int virtualWidth, int virtualHeight) {
        
        int boxW = Math.min(800, virtualWidth - 120);
        int boxH = Math.min(480, virtualHeight - 160);
        int boxX = virtualWidth / 2 - boxW / 2;
        int boxY = 60;

        UIStyle.drawInstructionBox(g2d, boxX, boxY, boxW, boxH);


        UIStyle.drawInstructionTitleLarge(g2d, "RANKING", virtualWidth / 2, boxY + 48);
        UIStyle.drawSeparatorLine(g2d, boxX + 24, boxY + 60, boxX + boxW - 24);


        List<RankingEntry> ranking = RankingManager.loadRanking();


        int contentX = boxX + 36;
        int startY = boxY + 96;
        g2d.setFont(UIStyle.FONT_TEXT2);
        g2d.setColor(UIStyle.COLOR_TEXT_WHITE);
        g2d.drawString("#", contentX, startY);
        g2d.drawString("Jugador", contentX + 50, startY);
        g2d.drawString("Puntos", contentX + 240, startY);
        g2d.drawString("Misiones", contentX + 360, startY);
        g2d.drawString("Fecha", contentX + 480, startY);


        int yPos = startY + 36;
        int position = 1;
        g2d.setFont(UIStyle.FONT_TEXT2);

        for (RankingEntry entry : ranking) {
            Color textColor;
            if (position == 1) textColor = new Color(200, 180, 100);
            else if (position == 2) textColor = new Color(180, 180, 180);
            else if (position == 3) textColor = new Color(180, 140, 100);
            else textColor = UIStyle.COLOR_TEXT_WHITE;

            if (position % 2 == 0) {
                g2d.setColor(new Color(0, 0, 0, 50));
                g2d.fillRect(boxX + 12, yPos - 20, boxW - 24, 28);
            }

            g2d.setColor(textColor);
            g2d.drawString(String.valueOf(position), contentX, yPos);

            String playerName = entry.getPlayerName();
            if (playerName.length() > 18) playerName = playerName.substring(0, 15) + "...";
            g2d.drawString(playerName, contentX + 50, yPos);

            g2d.drawString(String.valueOf(entry.getScore()), contentX + 240, yPos);
            g2d.drawString(String.valueOf(entry.getMissionsCompleted()), contentX + 360, yPos);
            g2d.drawString(entry.getDate(), contentX + 480, yPos);

            yPos += 34;
            position++;
            if (position > 10) break;
        }

        if (ranking.isEmpty()) {
            UIStyle.drawCenteredText(g2d, "No hay datos en el ranking todavia", virtualWidth / 2, boxY + boxH / 2 - 8, UIStyle.FONT_TITLE, UIStyle.COLOR_TEXT_WHITE);
            UIStyle.drawCenteredText(g2d, "¡Se el primero en jugar!", virtualWidth / 2, boxY + boxH / 2 + 32, UIStyle.FONT_TEXT2, UIStyle.COLOR_BORDER_GOLD);
        }


        int btnWidth = 220, btnHeight = 56;
        btnVolver = new Rectangle(virtualWidth / 2 - btnWidth / 2, boxY + boxH - btnHeight - 18, btnWidth, btnHeight);
        UIStyle.drawInstructionButton(g2d, "⬅ Volver", btnVolver.x, btnVolver.y, btnVolver.width, btnVolver.height, hoverVolver);
    }
}
