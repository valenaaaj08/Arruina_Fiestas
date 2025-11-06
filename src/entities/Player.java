package entities;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.File;
import java.io.IOException;

import input.Inputhandler;

public class Player {
	public double posX, posY, height, width, speed, initialX, initialY;
	private double hitboxWidth = 30;
	private double hitboxHeight = 30;
	private double hitboxOffsetX = 15;
	private double hitboxOffsetY = 35;
	
	private Inputhandler input;
	private boolean modoMision = false;
	private boolean moviendoDerecha = true;
	private BufferedImage juanchiRight;
	private BufferedImage juanchiDown;
	private BufferedImage juanchiLeft;
	private BufferedImage juanchiUp;
	
	private long lastShootTime = 0;
	private static final long SHOOT_COOLDOWN = 250;
	
	public Player(int comienzox, int comienzoy, Inputhandler input) {
		this.posX = comienzox;
		this.posY = comienzoy;
		this.initialX = comienzox;
        this.initialY = comienzoy;
		this.width = 60;
		this.height = 80;
		this.speed = 8;
		this.input = input;
		
		try {
			juanchiRight = ImageIO.read(new File("imagenes/juanchi1.png"));
			juanchiDown = ImageIO.read(new File("imagenes/juanchi2.png"));
			juanchiLeft = ImageIO.read(new File("imagenes/juanchi3.png"));
			juanchiUp = ImageIO.read(new File("imagenes/juanchi4.png"));
		} catch (IOException e) {
			System.err.println("Error al cargar las imagenes de Juanchi: " + e.getMessage());
		}
	}
	
    public enum Direction { UP, DOWN, LEFT, RIGHT }
    public Direction facingDirection = Direction.RIGHT;
    
    public double getCollisionX() {
        return posX + hitboxOffsetX;
    }

    public double getCollisionY() {
        return posY + hitboxOffsetY;
    }

    public double getCollisionWidth() {
        return hitboxWidth;
    }

    public double getCollisionHeight() {
        return hitboxHeight;
    }
	
	public void actualizar() {
        if (modoMision) {
            if (moviendoDerecha) {
                posX += speed;
                facingDirection = Direction.RIGHT;
                if (posX >= 760) {
                    moviendoDerecha = false;
                    posX = 760;
                }
            } else {
                posX -= speed;
                facingDirection = Direction.LEFT;
                if (posX <= 0) {
                    moviendoDerecha = true;
                    posX = 0;
                }
            }
        } else {
            double moveX = 0;
            double moveY = 0;
            if(input.w) { moveY -= 1; facingDirection = Direction.UP; }
            if(input.s) { moveY += 1; facingDirection = Direction.DOWN; }
            if(input.a) { moveX -= 1; facingDirection = Direction.LEFT; }
            if(input.d) { moveX += 1; facingDirection = Direction.RIGHT; }
            
            if(moveX != 0 && moveY != 0) {
                double length = Math.sqrt(moveX * moveX + moveY * moveY);
                moveX = moveX / length * speed;
                moveY = moveY / length * speed;
            } else {
                moveX *= speed;
                moveY *= speed;
            }
            
            posX += moveX;
            posY += moveY;
        }
    }
    
    public void actualizarConColisiones(levels.Room room) {
        if (modoMision) {
            if (moviendoDerecha) {
                double newX = posX + speed;
                if (newX <= 760 && canMoveTo(newX, posY, room)) {
                    posX = newX;
                    facingDirection = Direction.RIGHT;
                } else {
                    moviendoDerecha = false;
                }
            } else {
                double newX = posX - speed;
                if (newX >= 0 && canMoveTo(newX, posY, room)) {
                    posX = newX;
                    facingDirection = Direction.LEFT;
                } else {
                    moviendoDerecha = true;
                }
            }
        } else {
            double moveX = 0;
            double moveY = 0;
            if(input.w) { moveY -= 1; facingDirection = Direction.UP; }
            if(input.s) { moveY += 1; facingDirection = Direction.DOWN; }
            if(input.a) { moveX -= 1; facingDirection = Direction.LEFT; }
            if(input.d) { moveX += 1; facingDirection = Direction.RIGHT; }
            
            if(moveX != 0 && moveY != 0) {
                double length = Math.sqrt(moveX * moveX + moveY * moveY);
                moveX = moveX / length * speed;
                moveY = moveY / length * speed;
            } else {
                moveX *= speed;
                moveY *= speed;
            }
            
            double newX = posX + moveX;
            double newY = posY + moveY;
            
            if (canMoveTo(newX, newY, room)) {
                posX = newX;
                posY = newY;
            } else {
                if (canMoveTo(newX, posY, room)) {
                    posX = newX;
                } else if (canMoveTo(posX, newY, room)) {
                    posY = newY;
                }
            }
        }
    }
    
    public void setModoMision(boolean modo) {
        this.modoMision = modo;
    }
	
	
	
	public void dibujarJ(Graphics g) {
        BufferedImage currentImage = null;
        switch(facingDirection) {
            case RIGHT:
                currentImage = juanchiRight;
                break;
            case DOWN:
                currentImage = juanchiDown;
                break;
            case LEFT:
                currentImage = juanchiLeft;
                break;
            case UP:
                currentImage = juanchiUp;
                break;
        }
        
        if (currentImage != null) {
            g.drawImage(currentImage, (int)posX, (int)posY, (int)width, (int)height, null);
        } else {
            g.setColor(Color.GREEN);
            g.fillRect((int)posX, (int)posY, (int)width, (int)height);
        }
	}
	
	public void resetPosition() {
        this.posX = initialX;
        this.posY = initialY;
    }
	
    public double getCenterX() {
        return posX + width / 2;
    }
    public double getCenterY() {
        return posY + height / 2;
    }
    
    public boolean canShoot() {
        long currentTime = System.currentTimeMillis();
        return (currentTime - lastShootTime) >= SHOOT_COOLDOWN;
    }
    
    public void registerShoot() {
        lastShootTime = System.currentTimeMillis();
    }
    
    public long getCooldownRemaining() {
        long elapsed = System.currentTimeMillis() - lastShootTime;
        long remaining = SHOOT_COOLDOWN - elapsed;
        return remaining > 0 ? remaining : 0;
    }
    
    public void constrainToMapBounds(int mapWidth, int mapHeight) {
        double mapW = (double) mapWidth;
        double mapH = (double) mapHeight;
        
        if (posX < 0) {
            posX = 0;
        } else if (posX + width > mapW) {
            posX = mapW - width;
        }
        
        if (posY < 0) {
            posY = 0;
        } else if (posY + height > mapH) {
            posY = mapH - height;
        }
    }
    
    public boolean canMoveTo(double newX, double newY, levels.Room room) {
        if (room == null) return true;
        return !room.hasObstacleCollision(newX, newY, width, height);
    }
    
    public boolean moveToIfValid(double newX, double newY, levels.Room room) {
        if (canMoveTo(newX, newY, room)) {
            posX = newX;
            posY = newY;
            return true;
        }
        return false;
    }
}