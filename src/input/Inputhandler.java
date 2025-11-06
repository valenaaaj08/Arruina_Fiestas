package input;
import java.awt.event.KeyListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;

import core.Gamepanel;
import core.Gamestate;
import ui.Drawmenu;

import java.awt.event.KeyEvent;
import java.awt.Point;
import java.awt.Rectangle;
import music.BackgroundMusic;

public class Inputhandler implements KeyListener, MouseListener, MouseMotionListener{
	public boolean w,s,a,d,e,enter,esc,shoot;
	
	
    private Gamepanel game;

    public Inputhandler(Gamepanel game) {
        this.game = game;
    }
	
    private Point toVirtual(int x, int y) {
        double scaleX = game.getWidth() / (double) Gamepanel.VIRTUAL_WIDTH;
        double scaleY = game.getHeight() / (double) Gamepanel.VIRTUAL_HEIGHT;
        double scale;
        if (game.isUseContainScaling()) {
            scale = Math.min(scaleX, scaleY);
        } else {
            scale = Math.max(scaleX, scaleY);
        }
        int scaledW = (int) Math.round(Gamepanel.VIRTUAL_WIDTH * scale);
        int scaledH = (int) Math.round(Gamepanel.VIRTUAL_HEIGHT * scale);
        int offsetX = (game.getWidth() - scaledW) / 2;
        int offsetY = (game.getHeight() - scaledH) / 2;
        int vx = (int) Math.round((x - offsetX) / scale);
        int vy = (int) Math.round((y - offsetY) / scale);
        return new Point(vx, vy);
    }
	
	@Override 
	public void keyPressed(KeyEvent e) {
		if (game.nameInputDialog != null && game.nameInputDialog.isActive()) {
			game.nameInputDialog.handleKeyPressed(e.getKeyCode());
			return;
		}
		
		if (game.danceMission != null && game.danceMission.isMissionActive()) {
			char key = KeyEvent.getKeyText(e.getKeyCode()).toUpperCase().charAt(0);
			game.danceMission.handleKeyPress(key);
			return;
		}
		
		switch(e.getKeyCode()) {
		case KeyEvent.VK_W: w=true;break;
        case KeyEvent.VK_S: s = true; break;
        case KeyEvent.VK_A: a = true; break;
        case KeyEvent.VK_D: d = true; break;
        case KeyEvent.VK_E: this.e = true; break;
        case KeyEvent.VK_ENTER: enter = true; break;
        case KeyEvent.VK_ESCAPE: esc = true; break;
        case KeyEvent.VK_SPACE: shoot = true; break;
        case KeyEvent.VK_F:
            try {
                game.toggleScaleMode();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
            break;
        
		}
	}

	@Override
	public void keyTyped(KeyEvent e) {
		if (game.nameInputDialog != null && game.nameInputDialog.isActive()) {
			game.nameInputDialog.handleKeyTyped(e.getKeyChar());
		}
	}
	

	
	@Override
	public void keyReleased(KeyEvent e) {
        switch(e.getKeyCode()) {
        case KeyEvent.VK_W: w = false; break;
        case KeyEvent.VK_S: s = false; break;
        case KeyEvent.VK_A: a = false; break;
        case KeyEvent.VK_D: d = false; break;
        case KeyEvent.VK_E: this.e = false; break;
        case KeyEvent.VK_ENTER: enter = false; break;
        case KeyEvent.VK_ESCAPE: esc = false; break;
        case KeyEvent.VK_SPACE: shoot = false; break;
    }
		
	}
	
	
	// --- MOUSE ---
    public void mouseClicked(MouseEvent e) {
        Point v = toVirtual(e.getX(), e.getY());
        if (game.gameState == Gamestate.MENU) {
            if (Drawmenu.btnJugar.contains(v)) game.gameState = Gamestate.PLAYING;
            else if (Drawmenu.btnRanking.contains(v)) game.gameState = Gamestate.RANKING;
            else if (Drawmenu.btnDificultad.contains(v)) {
                core.DifficultyManager.siguienteDificultad();
            }
            else if (Drawmenu.btnSalir.contains(v)) System.exit(0);
        } else if (game.gameState == Gamestate.RANKING) {
            if (ui.RankingScreen.btnVolver != null && ui.RankingScreen.btnVolver.contains(v)) {
                game.gameState = Gamestate.MENU;
            }
        } else if (game.gameState == Gamestate.GAME_OVER) {
            if (game.gameOverScreen != null && game.gameOverScreen.isMenuButtonClicked(v.x, v.y)) {
                game.restartToMenu();
            }
    } else if (game.gameState == Gamestate.VICTORIA) {
            if (game.victoryScreen != null && game.victoryScreen.isMenuButtonClicked(v.x, v.y)) {
                game.restartToMenu();
            }
        } else if (game.gameState == Gamestate.PAUSE) {
            if (Drawmenu.btnContinuar.contains(v)) game.gameState = Gamestate.PLAYING;
            else if (Drawmenu.btnSalirMenu.contains(v)) game.restartToMenu();
            else if (Drawmenu.btnFullscreen.contains(v)) {
                // Alternar fullscreen
                Drawmenu.fullscreenEnabled = !Drawmenu.fullscreenEnabled;
                try { 
                    core.Game.setPantallaCompleta(Drawmenu.fullscreenEnabled); 
                } catch (Exception ex) { 
                    ex.printStackTrace(); 
                }
            } else if (Drawmenu.btnBorderless.contains(v)) {
                try {
                    game.toggleScaleMode();
                } catch (Exception ex) { ex.printStackTrace(); }
            } else if (!Drawmenu.fullscreenEnabled && Drawmenu.btnResolucion.contains(v)) {
                Drawmenu.nextResolution();
                game.changeResolution(Drawmenu.getCurrentResolutionWidth(), Drawmenu.getCurrentResolutionHeight());
            } else {
                double scaleX = game.getWidth() / (double) Gamepanel.VIRTUAL_WIDTH;
                double scaleY = game.getHeight() / (double) Gamepanel.VIRTUAL_HEIGHT;
                Rectangle scaledVol = null;
                if (Drawmenu.volBarRect != null) {
                    int sx = (int) Math.round(Drawmenu.volBarRect.x * scaleX);
                    int sy = (int) Math.round(Drawmenu.volBarRect.y * scaleY);
                    int sw = (int) Math.round(Drawmenu.volBarRect.width * scaleX);
                    int sh = (int) Math.round(Drawmenu.volBarRect.height * scaleY);
                    scaledVol = new Rectangle(sx, sy, Math.max(1, sw), Math.max(1, sh));
                }

                if (scaledVol != null && scaledVol.contains(e.getX(), e.getY())) {
                    int relX = e.getX() - scaledVol.x;
                    int segW = Math.max(1, scaledVol.width / 10);
                    int seg = relX / segW + 1;
                    if (seg < 1) seg = 1;
                    if (seg > 10) seg = 10;
                    BackgroundMusic.setVolumeLevel(seg);
                    System.out.println("Volumen actualizado a " + seg);
                } else if (Drawmenu.volBarRect != null && Drawmenu.volBarRect.contains(v)) {
                    int relX = v.x - Drawmenu.volBarRect.x;
                    int segW = Math.max(1, Drawmenu.volBarRect.width / 10);
                    int seg = relX / segW + 1;
                    if (seg < 1) seg = 1;
                    if (seg > 10) seg = 10;
                    BackgroundMusic.setVolumeLevel(seg);
                    System.out.println("Volumen actualizado a " + seg);
                }
            }
        } 
        game.repaint();
    }

    public void mouseMoved(MouseEvent e) {
        Point v = toVirtual(e.getX(), e.getY());
        if (game.gameState == Gamestate.MENU) {
            Drawmenu.hoverJugar = Drawmenu.btnJugar.contains(v);
            Drawmenu.hoverRanking = Drawmenu.btnRanking.contains(v);
            Drawmenu.hoverDificultad = Drawmenu.btnDificultad.contains(v);
            Drawmenu.hoverSalir = Drawmenu.btnSalir.contains(v);
        } else if (game.gameState == Gamestate.RANKING) {
            if (ui.RankingScreen.btnVolver != null) {
                ui.RankingScreen.hoverVolver = ui.RankingScreen.btnVolver.contains(v);
            }
        } else if (game.gameState == Gamestate.GAME_OVER) {
            if (game.gameOverScreen != null) {
                game.gameOverScreen.updateMousePosition(v.x, v.y);
            }
    } else if (game.gameState == Gamestate.VICTORIA) {
            if (game.victoryScreen != null) {
                game.victoryScreen.updateMousePosition(v.x, v.y);
            }
        } else if (game.gameState == Gamestate.PAUSE) {
            Drawmenu.hoverContinuar = Drawmenu.btnContinuar.contains(v);
            Drawmenu.hoverSalirMenu = Drawmenu.btnSalirMenu.contains(v);
            Drawmenu.hoverResolucion = Drawmenu.btnResolucion.contains(v) && !Drawmenu.fullscreenEnabled;
            Drawmenu.hoverFullscreen = Drawmenu.btnFullscreen != null && Drawmenu.btnFullscreen.contains(v);
            Drawmenu.hoverBorderless = Drawmenu.btnBorderless != null && Drawmenu.btnBorderless.contains(v);
        }
        game.repaint();
    }

    public void mousePressed(MouseEvent e) {}
    public void mouseReleased(MouseEvent e) {}
    public void mouseEntered(MouseEvent e) {}
    public void mouseExited(MouseEvent e) {}
    public void mouseDragged(MouseEvent e) {}

}