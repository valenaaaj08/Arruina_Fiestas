package ui;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;

import core.Gamepanel;
import music.BackgroundMusic;

public class Drawmenu {

	public static Rectangle btnJugar;
	public static Rectangle btnRanking;
	public static Rectangle btnDificultad;
	public static Rectangle btnSalir;
	public static boolean hoverJugar = false;
	public static boolean hoverRanking = false;
	public static boolean hoverDificultad = false;
	public static boolean hoverSalir = false;
    public static Rectangle btnContinuar, btnSalirMenu, btnResolucion;
    public static Rectangle btnFullscreen;
    public static Rectangle btnBorderless;
    public static boolean hoverContinuar = false, hoverSalirMenu = false, hoverResolucion = false;
    public static boolean hoverFullscreen = false;
    public static boolean hoverBorderless = false;

    public static boolean fullscreenEnabled = true;
	public static Rectangle volBarRect; 
	
	private static final String[][] RESOLUTIONS = {
		{"320x240", "320", "240"},
		{"640x480", "640", "480"},
		{"854x480", "854", "480"},
		{"800x600", "800", "600"},
		{"1920x1080", "1920", "1080"}
	};
    private static int currentResolutionIndex = 4; 
	
	public Drawmenu() {

    int mainBtnW = 200, mainBtnH = 60;
    btnJugar = new Rectangle((Gamepanel.VIRTUAL_WIDTH - mainBtnW) / 2, Gamepanel.VIRTUAL_HEIGHT / 2 - 100, mainBtnW, mainBtnH);
    btnRanking = new Rectangle((Gamepanel.VIRTUAL_WIDTH - mainBtnW) / 2, Gamepanel.VIRTUAL_HEIGHT / 2 - 20, mainBtnW, mainBtnH);
    btnDificultad = new Rectangle((Gamepanel.VIRTUAL_WIDTH - mainBtnW) / 2, Gamepanel.VIRTUAL_HEIGHT / 2 + 60, mainBtnW, mainBtnH);
    btnSalir = new Rectangle((Gamepanel.VIRTUAL_WIDTH - mainBtnW) / 2, Gamepanel.VIRTUAL_HEIGHT / 2 + 140, mainBtnW, mainBtnH);

    int pauseBtnW = 250;
    int pauseBtnH = 45;  
    int spacing = 15;    
    int numButtons = 5;  
    int volBarHeight = 25;
    int extraGap = 8;
    int totalStackHeight = pauseBtnH * numButtons + spacing * (numButtons - 1) + extraGap + volBarHeight;


    int startY = (Gamepanel.VIRTUAL_HEIGHT - totalStackHeight) / 2 + 40;
    if (startY < 40) startY = 40; 


    btnContinuar = new Rectangle((Gamepanel.VIRTUAL_WIDTH - pauseBtnW) / 2, startY, pauseBtnW, pauseBtnH);
    btnResolucion = new Rectangle((Gamepanel.VIRTUAL_WIDTH - pauseBtnW) / 2, startY + spacing + pauseBtnH, pauseBtnW, pauseBtnH);
    btnFullscreen = new Rectangle((Gamepanel.VIRTUAL_WIDTH - pauseBtnW) / 2, startY + (spacing + pauseBtnH) * 2, pauseBtnW, pauseBtnH);
    btnBorderless = new Rectangle((Gamepanel.VIRTUAL_WIDTH - pauseBtnW) / 2, startY + (spacing + pauseBtnH) * 3, pauseBtnW, pauseBtnH);
    btnSalirMenu = new Rectangle((Gamepanel.VIRTUAL_WIDTH - pauseBtnW) / 2, startY + (spacing + pauseBtnH) * 4, pauseBtnW, pauseBtnH);


    int volY = startY + (spacing + pauseBtnH) * 5 + extraGap;


    if (volY + volBarHeight > Gamepanel.VIRTUAL_HEIGHT - 10) {
        volY = Gamepanel.VIRTUAL_HEIGHT - volBarHeight - 10;
    }
    
    volBarRect = new Rectangle((Gamepanel.VIRTUAL_WIDTH - 300) / 2, volY, 300, volBarHeight);
	}

	

    public void dibujarPauseMenu(Graphics2D g2d, int Virtualwidth, int Virtualheight) {

        g2d.setColor(new Color(UIStyle.BACKGROUND_DARK.getRed(), UIStyle.BACKGROUND_DARK.getGreen(), UIStyle.BACKGROUND_DARK.getBlue(), 220));
        g2d.fillRect(0, 0, Virtualwidth, Virtualheight);
        UIStyle.drawScanlines(g2d, Virtualwidth, Virtualheight);


        int boxW = Math.min(600, Virtualwidth - 160);
        int boxH = Math.min(500, Virtualheight - 140);
        int boxX = (Virtualwidth - boxW) / 2;
        int boxY = (Virtualheight - boxH) / 2;
        UIStyle.drawInstructionBox(g2d, boxX, boxY, boxW, boxH);


        UIStyle.drawInstructionTitleLarge(g2d, "PAUSA", Virtualwidth / 2, boxY + 64);


        UIStyle.drawInstructionButton(g2d, "CONTINUAR", btnContinuar.x, btnContinuar.y, btnContinuar.width, btnContinuar.height, hoverContinuar);
        UIStyle.drawInstructionButton(g2d, RESOLUTIONS[currentResolutionIndex][0], btnResolucion.x, btnResolucion.y, btnResolucion.width, btnResolucion.height, hoverResolucion && !fullscreenEnabled);
        UIStyle.drawInstructionButton(g2d, fullscreenEnabled ? "FULLSCREEN: SI" : "FULLSCREEN: NO", btnFullscreen.x, btnFullscreen.y, btnFullscreen.width, btnFullscreen.height, hoverFullscreen);
        
        boolean blackbarsOn = true;
        try {
            if (core.Game.getPanelJuego() != null) blackbarsOn = core.Game.getPanelJuego().isUseContainScaling();
        } catch (Exception ex) { /* ignore */ }
        String borderLabel = blackbarsOn ? "BARRAS NEGRAS: SI (F)" : "BARRAS NEGRAS: NO (F)";
        UIStyle.drawInstructionButton(g2d, borderLabel, btnBorderless.x, btnBorderless.y, btnBorderless.width, btnBorderless.height, hoverBorderless);
        UIStyle.drawInstructionButton(g2d, "SALIR AL MENU", btnSalirMenu.x, btnSalirMenu.y, btnSalirMenu.width, btnSalirMenu.height, hoverSalirMenu);


        int currentVol = BackgroundMusic.getCurrentVolume();
        int volX = volBarRect.x;
        int volY = volBarRect.y;
        int volW = volBarRect.width;
        int volH = volBarRect.height;


        UIStyle.drawPixelBorder(g2d, volX - 2, volY - 2, volW + 4, volH + 4, UIStyle.COLOR_BORDER_GOLD);


        g2d.setFont(UIStyle.FONT_TEXT2);
        g2d.setColor(UIStyle.COLOR_TEXT_WHITE);
        g2d.drawString("VOLUMEN:", volX - 120, volY + volH - 2);


        int segCount = 10;
        int segW = (volW - (segCount - 1) * 4) / segCount; 
        for (int i = 0; i < segCount; i++) {
            int sx = volX + i * (segW + 4);
            if (i < currentVol) {
                g2d.setColor(UIStyle.COLOR_BORDER_GOLD);
            } else {
                g2d.setColor(new Color(40, 40, 50, 180));
            }
            g2d.fillRoundRect(sx, volY, segW, volH, 4, 4);
            UIStyle.drawPixelBorder(g2d, sx, volY, segW, volH, new Color(80, 80, 100));
        }


        g2d.setColor(UIStyle.COLOR_TEXT_WHITE);
        g2d.drawString(String.valueOf(currentVol), volX + volW + 15, volY + volH - 2);
    }


    public void dibujarMenuInicio(Graphics2D g2d, int Virtualwidth, int Virtualheight) {

        g2d.setColor(UIStyle.BACKGROUND_DARK);
        g2d.fillRect(0, 0, Virtualwidth, Virtualheight);
        UIStyle.drawScanlines(g2d, Virtualwidth, Virtualheight);


        int boxW = Math.min(700, Virtualwidth - 120);
        int boxH = Math.min(460, Virtualheight - 160);
        int boxX = (Virtualwidth - boxW) / 2;
        int boxY = (Virtualheight - boxH) / 2;
        UIStyle.drawInstructionBox(g2d, boxX, boxY, boxW, boxH);

        UIStyle.drawInstructionTitleLarge(g2d, "ARRUINA FIESTAS", Virtualwidth / 2, boxY + 80);


        g2d.setFont(UIStyle.FONT_TEXT2);
        g2d.setColor(new Color(150,150,170));
        String subtitle = "La mejor forma de arruinar una fiesta";
        int subW = g2d.getFontMetrics().stringWidth(subtitle);
        g2d.drawString(subtitle, Virtualwidth / 2 - subW / 2, boxY + 110);


        UIStyle.drawInstructionButton(g2d, "JUGAR", btnJugar.x, btnJugar.y, btnJugar.width, btnJugar.height, hoverJugar);
        UIStyle.drawInstructionButton(g2d, "RANKING", btnRanking.x, btnRanking.y, btnRanking.width, btnRanking.height, hoverRanking);


    String diffText = "MODO: " + core.DifficultyManager.getDificultad().getNombre();
        UIStyle.drawInstructionButton(g2d, diffText, btnDificultad.x, btnDificultad.y, btnDificultad.width, btnDificultad.height, hoverDificultad);
        
        UIStyle.drawInstructionButton(g2d, "SALIR", btnSalir.x, btnSalir.y, btnSalir.width, btnSalir.height, hoverSalir);
        
        
    }

    public static void nextResolution() {
        currentResolutionIndex = (currentResolutionIndex + 1) % RESOLUTIONS.length;
    }


    public static int getCurrentResolutionWidth() {
        return Integer.parseInt(RESOLUTIONS[currentResolutionIndex][1]);
    }


    public static int getCurrentResolutionHeight() {
        return Integer.parseInt(RESOLUTIONS[currentResolutionIndex][2]);
    }
    

    public static String getCurrentResolutionName() {
        return RESOLUTIONS[currentResolutionIndex][0];
    }

}