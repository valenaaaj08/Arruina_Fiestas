package ui;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.io.BufferedReader;

import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

import entities.NPC;

public class Dialoguemanager {

    private List<String> dialogues;
    private int lineaactual;

    public Dialoguemanager() {
        this.dialogues = new ArrayList<>();
        this.lineaactual = 0;
    }

    public static List<List<String>> cargarDialogos() throws IOException {
        java.util.Map<Integer, List<String>> map = new java.util.HashMap<>();
        BufferedReader br = new BufferedReader(
            new InputStreamReader(Dialoguemanager.class.getResourceAsStream("/utils/NPCdialogs.txt"))
        );
        String linea;
        List<String> actual = null;
        Integer currentId = null;
        int maxId = 0;

        while ((linea = br.readLine()) != null) {
            linea = linea.trim();
            if (linea.startsWith("#")) {
                try {
                    String numStr = linea.substring(1).trim();
                    if (!numStr.isEmpty()) {
                        currentId = Integer.parseInt(numStr);
                        maxId = Math.max(maxId, currentId);
                        actual = new ArrayList<>();
                        map.put(currentId, actual);
                    } else {
                        currentId = null;
                        actual = new ArrayList<>();
                    }
                } catch (NumberFormatException ex) {
                    currentId = null;
                    actual = new ArrayList<>();
                }
            } else if (!linea.isEmpty()) {
                if (actual != null) actual.add(linea);
            }
        }

        br.close();

        List<List<String>> dialogos = new ArrayList<>();
        for (int i = 1; i <= Math.max(maxId, map.size()); i++) {
            if (map.containsKey(i)) dialogos.add(map.get(i));
            else dialogos.add(new ArrayList<>());
        }


        try {
            StringBuilder sb = new StringBuilder("[Dialoguemanager] Diálogos cargados: ");
            for (int i = 0; i < dialogos.size(); i++) {
                sb.append("#" + (i+1) + "(" + dialogos.get(i).size() + ") ");
            }
            System.out.println(sb.toString());
        } catch (Exception ex) { }

        return dialogos;
    }

    public static void dibujarCartel(Graphics g, String texto, int Virtualwidth, int Virtualheight) {
        Graphics2D g2d = (Graphics2D) g;

        int dialogWidth = 400;
        int dialogHeight = 80;
        int dialogX = Virtualwidth / 2 - dialogWidth / 2;
        int dialogY = Virtualheight - dialogHeight - 40;

        UIStyle.drawInstructionBox(g2d, dialogX, dialogY, dialogWidth, dialogHeight);


        g2d.setFont(new Font("Arial", Font.PLAIN, 16));
        g2d.setColor(Color.WHITE);
        FontMetrics fm = g2d.getFontMetrics();
        int textWidth = fm.stringWidth(texto);
        g2d.drawString(texto, dialogX + (dialogWidth - textWidth)/2, dialogY + dialogHeight/2 + fm.getAscent()/2);
    }

    public static void dibujarE(Graphics2D g2d, NPC npc) {

        String texto;
        Color bgColor;


        if (npc.isOptional() || (npc.getid() >= 1 && npc.getid() <= 4)) {
            texto = "E";
            bgColor = new Color(100, 200, 100, 220); 
        } else {

            texto = "E";
            bgColor = new Color(255, 215, 0, 220);
        }
        
        g2d.setFont(UIStyle.FONT_BUTTON.deriveFont(java.awt.Font.BOLD, 18f));

        FontMetrics fm = g2d.getFontMetrics();
        int textW = fm.stringWidth(texto);
        int textH = fm.getHeight();

        int npcW = (npc.getImage() != null) ? 60 : 40;

        int cx = (int) npc.getPosX() + npcW / 2;
        int cy = (int) npc.getPosY();

        int w = textW + 20;
        int h = textH + 8;
        int x = cx - w / 2;
        int y = cy - h - 8; 


        Color blackBg = new Color(0, 0, 0, 220);
        g2d.setColor(blackBg);
        g2d.fillRoundRect(x, y, w, h, 10, 10);


        g2d.setColor(bgColor);
        g2d.fillRoundRect(x + 2, y + 2, w - 4, h - 4, 8, 8);


        g2d.setColor(Color.BLACK);
        int textX = x + (w - textW) / 2;
        int textY = y + ((h - textH) / 2) + fm.getAscent();
        g2d.drawString(texto, textX, textY);
    }

    public String getlineaactual() {
        if (lineaactual >= 0 && lineaactual < dialogues.size()) {
            return dialogues.get(lineaactual);
        }
        return null;
    }

    public String lineasiguiente() {
        if (lineaactual < dialogues.size() - 1) {
            lineaactual++;
        }
        return null;
    }

    public boolean maslineas() {
        return lineaactual < dialogues.size() - 1;
    }

    public void reset() {
        lineaactual = 0;
    }
}
