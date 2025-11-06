package levels;

import entities.NPC;
import entities.RoomToken;
import entities.Obstacle;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.File;
import java.io.IOException;

public class RoomManager {
    private Map<Integer, Room> rooms;
    private Room currentRoom;
    private List<List<String>> npcDialogos;
    
    private BufferedImage mauroImage;
    private BufferedImage osoImage;
    private BufferedImage randomImage;
    private BufferedImage n4Image;
    private BufferedImage n5Image;
    private BufferedImage amandaImage;
    private BufferedImage npc1Image;
    private BufferedImage tomasImage;
    
    public RoomManager(List<List<String>> npcDialogos) {
        this.rooms = new HashMap<>();
        this.npcDialogos = npcDialogos;
        loadNPCImages();
        initializeRooms();
    }
    
    private void loadNPCImages() {
        try {
            mauroImage = ImageIO.read(new File("imagenes/mauro.png"));
            System.out.println("[RoomManager] Imagen de Mauro (NPC1) cargada exitosamente.");
        } catch (IOException e) {
            System.err.println("[RoomManager] Error al cargar la imagen de Mauro: " + e.getMessage());
            mauroImage = null;
        }
        
        try {
            osoImage = ImageIO.read(new File("imagenes/oso.png"));
            System.out.println("[RoomManager] Imagen de Oso (NPC2) cargada exitosamente.");
        } catch (IOException e) {
            System.err.println("[RoomManager] Error al cargar la imagen de Oso: " + e.getMessage());
            osoImage = null;
        }
        
        try {
            randomImage = ImageIO.read(new File("imagenes/random.png"));
            System.out.println("[RoomManager] Imagen de Random (NPC3) cargada exitosamente.");
        } catch (IOException e) {
            System.err.println("[RoomManager] Error al cargar la imagen de Random: " + e.getMessage());
            randomImage = null;
        }
        
        try {
            n4Image = ImageIO.read(new File("imagenes/N4.png"));
            System.out.println("[RoomManager] Imagen de N4 (NPC4) cargada exitosamente.");
        } catch (IOException e) {
            System.err.println("[RoomManager] Error al cargar la imagen de N4: " + e.getMessage());
            n4Image = null;
        }
        
        try {
            n5Image = ImageIO.read(new File("imagenes/N5.png"));
            System.out.println("[RoomManager] Imagen de N5 (NPC5) cargada exitosamente.");
        } catch (IOException e) {
            System.err.println("[RoomManager] Error al cargar la imagen de N5: " + e.getMessage());
            n5Image = null;
        }

        try {
            amandaImage = ImageIO.read(new File("imagenes/amanda.png"));
            System.out.println("[RoomManager] Imagen de Amanda cargada exitosamente.");
        } catch (IOException e) {
            System.err.println("[RoomManager] Error al cargar la imagen de Amanda: " + e.getMessage());
            amandaImage = null;
        }

        try {
            npc1Image = ImageIO.read(new File("imagenes/npc1.png"));
            System.out.println("[RoomManager] Imagen de npc1 cargada exitosamente.");
        } catch (IOException e) {
            System.err.println("[RoomManager] Error al cargar la imagen de npc1: " + e.getMessage());
            npc1Image = null;
        }

        try {
            tomasImage = ImageIO.read(new File("imagenes/tomas.png"));
            System.out.println("[RoomManager] Imagen de Tomás cargada exitosamente.");
        } catch (IOException e) {
            System.err.println("[RoomManager] Error al cargar la imagen de Tomás: " + e.getMessage());
            tomasImage = null;
        }
    }
    
    private void initializeRooms() {
        Room mainRoom = new Room(0, "Sala Principal", "imagenes/salonprincipal.jpg");
        mainRoom.setBackgroundColor(new java.awt.Color(70, 50, 90));
        
        NPC npc1 = new NPC(100, 150, 1, npcDialogos.get(0));
        npc1.setImage(n4Image);
        mainRoom.addNPC(npc1);
        
        NPC npc5 = new NPC(700, 120, 5, npcDialogos.size() > 4 ? npcDialogos.get(4) : new ArrayList<>());
        npc5.setImage(mauroImage);
        mainRoom.addNPC(npc5);
        
        NPC npc10 = new NPC(1100, 300, 10, npcDialogos.size() > 9 ? npcDialogos.get(9) : new ArrayList<>(), true);
        mainRoom.addNPC(npc10);
        
    NPC npc6 = new NPC(900, 350, 6, npcDialogos.size() > 5 ? npcDialogos.get(5) : new ArrayList<>());
    npc6.setImage(osoImage);
    mainRoom.addNPC(npc6);
        
        mainRoom.addToken(new RoomToken(1000, 600, 1, "Cocina"));
        mainRoom.addToken(new RoomToken(640, 600, 2, "Patio"));
        mainRoom.addToken(new RoomToken(300, 600, 3, "Sótano"));
        
    Obstacle mesaPrincipal = new Obstacle(900, 70, 40, 80, "imagenes/salonprincipal1.png");
    mainRoom.addObstacle(mesaPrincipal);

    Obstacle mesaAux = new Obstacle(560, 50, 150, 100, "imagenes/salonprincipal2.png");
    mainRoom.addObstacle(mesaAux);

    Obstacle estanteria = new Obstacle(720, 25, 100, 120, "imagenes/salonprincipal3.png");
    mainRoom.addObstacle(estanteria);

    Obstacle silla = new Obstacle(150, 150, 60, 60, "imagenes/salonprincipal4.png");
    mainRoom.addObstacle(silla);

    Obstacle muebleGrande = new Obstacle(1170, 250, 100, 100, "imagenes/salonprincipal5.png");
    muebleGrande.setHitboxInsets(0.12, 0.08, 0.12, 0.08);
    mainRoom.addObstacle(muebleGrande);

    Obstacle decor = new Obstacle(820, 50, 100, 90, "imagenes/salonprincipal6.png");
    mainRoom.addObstacle(decor);
        
        rooms.put(0, mainRoom);
        
        Room kitchen = new Room(1, "Cocina", "imagenes/cocina2.jpg");
        kitchen.setBackgroundColor(new java.awt.Color(90, 70, 50));
        
        NPC npc2 = new NPC(140, 180, 2, npcDialogos.size() > 1 ? npcDialogos.get(1) : new ArrayList<>());
        npc2.setImage(osoImage);
        kitchen.addNPC(npc2);
        
        NPC npc11 = new NPC(970, 80, 11, npcDialogos.size() > 10 ? npcDialogos.get(10) : new ArrayList<>(), true);
        kitchen.addNPC(npc11);
        
        kitchen.addObstacle(new Obstacle(750, 25, 100, 100, "imagenes/cocina1.png"));
        kitchen.addObstacle(new Obstacle(850, 40, 120, 80, "imagenes/cocina3.png"));
        kitchen.addObstacle(new Obstacle(900, 100, 50, 60, "imagenes/cocina5.png"));
        kitchen.addObstacle(new Obstacle(970, 25, 90, 90, "imagenes/cocina6.png"));
        kitchen.addObstacle(new Obstacle(200, 200, 110, 70, "imagenes/cocina12.png"));
        kitchen.addObstacle(new Obstacle(1050, 50, 250, 150, "imagenes/cocina13.png"));
        kitchen.addObstacle(new Obstacle(1050, 5, 100, 80, "imagenes/cocina2.png"));
        
        kitchen.addToken(new RoomToken(640, 600, 0, "Volver"));
        
        rooms.put(1, kitchen);
        
        Room patio = new Room(2, "Patio", "imagenes/patio.jpg");
        patio.setBackgroundColor(new java.awt.Color(50, 90, 70));
        
        NPC npc3 = new NPC(500, 150, 3, npcDialogos.size() > 2 ? npcDialogos.get(2) : new ArrayList<>());
        npc3.setImage(npc1Image);
        patio.addNPC(npc3);
        
        NPC npc7 = new NPC(100, 350, 7, npcDialogos.size() > 6 ? npcDialogos.get(6) : new ArrayList<>());
        npc7.setImage(randomImage);
        patio.addNPC(npc7);
        
        NPC npc8 = new NPC(1020, 350, 8, npcDialogos.size() > 7 ? npcDialogos.get(7) : new ArrayList<>());
        npc8.setImage(n5Image);
        patio.addNPC(npc8);
        
        NPC npc13 = new NPC(1080, 750, 13, npcDialogos.size() > 12 ? npcDialogos.get(12) : new ArrayList<>(), true);
        patio.addNPC(npc13);
        
        patio.setSpawnPoint(990, 780);
        
        Obstacle areaRestringida = new Obstacle(60, 502, 680, 449);
        patio.addObstacle(areaRestringida);
        
        Obstacle patio1 = new Obstacle(1050, 300, 80, 100, "imagenes/patio1.png");
        patio1.setHitboxInsets(0.1, 0.1, 0.1, 0.2);
        patio.addObstacle(patio1);
        
        Obstacle patio2 = new Obstacle(1050, 400, 80, 100, "imagenes/patio1.png");
        patio2.setHitboxInsets(0.15, 0.1, 0.15, 0.2);
        patio.addObstacle(patio2);
        
        Obstacle patio3 = new Obstacle(700, 410, 75, 65, "imagenes/patio3.png");
        patio3.setHitboxInsets(0.1, 0.1, 0.1, 0.25);
        patio.addObstacle(patio3);
        
        Obstacle patio4 = new Obstacle(1050, 200, 80, 100, "imagenes/patio1.png");
        patio4.setHitboxInsets(0.12, 0.1, 0.12, 0.2);
        patio.addObstacle(patio4);
        
        Obstacle patio5 = new Obstacle(600, 410, 75, 65, "imagenes/patio5.png");
        patio5.setHitboxInsets(0.1, 0.15, 0.1, 0.2);
        patio.addObstacle(patio5);
        
        Obstacle patio6 = new Obstacle(200, 400, 80, 100, "imagenes/patio6.png");
        patio6.setHitboxInsets(0.15, 0.1, 0.15, 0.25);
        patio.addObstacle(patio6);
        
        Obstacle patio7 = new Obstacle(500, 410, 90, 85, "imagenes/patio7.png");
        patio7.setHitboxInsets(0.1, 0.1, 0.1, 0.2);
        patio.addObstacle(patio7);
        
        Obstacle patio8 = new Obstacle(100, 425, 85, 75, "imagenes/patio8.png");
        patio8.setHitboxInsets(0.12, 0.15, 0.12, 0.2);
        patio.addObstacle(patio8);
        
        Obstacle patio9 = new Obstacle(450, 530, 80, 70, "imagenes/patio9.png");
        patio9.setHitboxInsets(0.15, 0.1, 0.15, 0.25);
        patio.addObstacle(patio9);
        
        Obstacle patio10 = new Obstacle(550, 550, 95, 80, "imagenes/patio10.png");
        patio10.setHitboxInsets(0.1, 0.1, 0.1, 0.2);
        patio.addObstacle(patio10);
        
        Obstacle patio11 = new Obstacle(750, 800, 85, 75, "imagenes/patio11.png");
        patio11.setHitboxInsets(0.12, 0.15, 0.12, 0.2);
        patio.addObstacle(patio11);
        
        patio.addToken(new RoomToken(950, 900, 0, "Volver"));
        
        rooms.put(2, patio);
        
        Room basement = new Room(3, "Sotano", "imagenes/sotano2.jpg");
        basement.setBackgroundColor(new java.awt.Color(30, 30, 40));
        
        NPC npc4 = new NPC(400, 450, 4, npcDialogos.size() > 3 ? npcDialogos.get(3) : new ArrayList<>());
        npc4.setImage(n5Image);
        basement.addNPC(npc4);
        
        NPC npc9Mission = new NPC(700, 400, 9, npcDialogos.size() > 8 ? npcDialogos.get(8) : new ArrayList<>());
        npc9Mission.setImage(tomasImage);
        basement.addNPC(npc9Mission);
        
        NPC npc12 = new NPC(1000, 350, 12, npcDialogos.size() > 11 ? npcDialogos.get(11) : new ArrayList<>(), true);
        basement.addNPC(npc12);
        
        NPC npc15 = new NPC(110, 150, 15, npcDialogos.size() > 14 ? npcDialogos.get(14) : new ArrayList<>(), true);
        basement.addNPC(npc15);
        
        basement.addObstacle(new Obstacle(500, 70, 50, 60, "imagenes/sotano1.png"));
        basement.addObstacle(new Obstacle(530, 70, 50, 60, "imagenes/sotano2.png"));
        basement.addObstacle(new Obstacle(460, 70, 50, 60, "imagenes/sotano3.png"));
        basement.addObstacle(new Obstacle(650, 85, 85, 85, "imagenes/sotano4.png"));
        basement.addObstacle(new Obstacle(750, 85, 95, 75, "imagenes/sotano5.png"));
        basement.addObstacle(new Obstacle(850, 60, 110, 100, "imagenes/sotano6.png"));
        basement.addObstacle(new Obstacle(90, 550, 75, 95, "imagenes/sotano7.png"));
        basement.addObstacle(new Obstacle(85, 70, 120, 80, "imagenes/sotano8.png"));
        basement.addObstacle(new Obstacle(50, 300, 50, 80, "imagenes/sotano9.png"));
        basement.addObstacle(new Obstacle(50, 380, 45, 45, "imagenes/sotano10.png"));
        basement.addObstacle(new Obstacle(50, 110, 50, 50, "imagenes/sotano11.png"));
        basement.addObstacle(new Obstacle(1200, 60, 100, 150, "imagenes/sotano12.png"));
        
        basement.addToken(new RoomToken(640, 600, 0, "Volver"));
        
        rooms.put(3, basement);


        currentRoom = rooms.get(0);

        assignAmandaToOptionalNPCs();

        try {
            System.out.println("[RoomManager] NPCs cargados por habitación:");
            for (Room r : rooms.values()) {
                for (NPC npc : r.getNPCs()) {
                    java.util.List<String> d = npc.getdialogos();
                    int lines = d == null ? 0 : d.size();
                    String first = (d != null && !d.isEmpty()) ? d.get(0) : "<empty>";
                    System.out.println("  Room " + r.getRoomName() + " - NPC " + npc.getid() + " -> lines=" + lines + " first='" + first + "'");
                }
            }
        } catch (Exception ex) { ex.printStackTrace(); }
    }

    private void assignAmandaToOptionalNPCs() {
        if (amandaImage == null) return;

        for (Room room : rooms.values()) {
            for (NPC npc : room.getNPCs()) {
                if (npc.isOptional()) {
                    npc.setImage(amandaImage);
                    System.out.println("[RoomManager] Asignada imagen de Amanda a NPC opcional #" + npc.getid());
                }
            }
        }
    }
    
    /**
     * Cambia a una habitacion especifica
     */
    public void changeRoom(int roomId) {
        if (rooms.containsKey(roomId)) {
            currentRoom = rooms.get(roomId);
            System.out.println("Cambiado a habitación: " + currentRoom.getRoomName());
            // Retornar las coordenadas de spawn de la nueva habitación
            System.out.println("Spawn point: (" + currentRoom.getSpawnX() + ", " + currentRoom.getSpawnY() + ")");
        } else {
            System.out.println("Habitacion no encontrada: " + roomId);
        }
    }
    
    public double[] getSpawnPoint() {
        if (currentRoom != null) {
            return new double[]{currentRoom.getSpawnX(), currentRoom.getSpawnY()};
        }
        return new double[]{640, 360}; // Default spawn point if no room is set
    }
    
    /**
     * Obtiene la habitacion actual
     */
    public Room getCurrentRoom() {
        return currentRoom;
    }
    
    /**
     * Obtiene los NPCs de la habitacion actual
     */
    public List<NPC> getCurrentRoomNPCs() {
        return currentRoom.getNPCs();
    }
    
    /**
     * Verifica si el jugador esta cerca de un token en la habitacion actual
     */
    public int checkTokenInteraction(double playerX, double playerY) {
        return currentRoom.checkTokenInteraction(playerX, playerY);
    }
    
    /**
     * Agrega un NPC a una habitacion especifica
     */
    public void addNPCToRoom(int roomId, NPC npc) {
        if (rooms.containsKey(roomId)) {
            rooms.get(roomId).addNPC(npc);
        }
    }
    
    /**
     * Agrega un token a una habitacion especifica
     */
    public void addTokenToRoom(int roomId, RoomToken token) {
        if (rooms.containsKey(roomId)) {
            rooms.get(roomId).addToken(token);
        }
    }
}
