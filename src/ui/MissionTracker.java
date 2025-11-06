package ui;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

public class MissionTracker {
    private boolean[] completedMissions = new boolean[10];
    private int currentMissionIndex = 1;
    private int failedMissions = 0;
    private static final int MAX_FAILURES = 2;
    
    private int[] missionOrder = {1, 2, 3, 4, 9, 5, 6, 8, 7};
    private int currentOrderIndex = 0;
    private boolean tragosCanBeDoneSimultaneously = false;
    
    private boolean tomasMissionActive = false;
    private int tragosEntregados = 0;
    private int tragosRequeridos = 20;
    private boolean tomasMissionStarted = false;
    
    private String[] missionNames = {
        "",
        "Habla con el instigador",
        "Escucha el plan de acción",
        "Únete a la conspiración",         // Índice 3 = NPC 3 - Preparación
        "Recibe las instrucciones",        // Índice 4 = NPC 4 - Preparación
        "Gánale la pulseada a Mauro",      // Índice 5 = NPC 5 - Mauro
        "Dispara al Colo dormido",         // Índice 6 = NPC 6 - Colo
        "Sobrevive al POGO",               // Índice 7 = NPC 7 - POGO
        "Protege al Hacha",                // Índice 8 = NPC 8 - JP
        "Lleva tragos a Tomás"             // Índice 9 = NPC 9 - Tomás
    };
    
    private String[] missionRooms = {
        "",
        "Sala Principal",                  // NPC 1
        "Cocina",                          // NPC 2
        "Patio",                           // NPC 3
        "Sótano",                          // NPC 4
        "Sala Principal",                  // NPC 5 - Mauro
        "Sala Principal",                  // NPC 6 - Colo
        "Patio",                           // NPC 7 - POGO
        "Patio",                           // NPC 8 - JP
        "Sótano"                           // NPC 9 - Tomás
    };
    
    public MissionTracker() {
        // Todas las misiones empiezan como no completadas
    }
    
    public void completeMission(int npcId) {
        completeMission(npcId, null);
    }
    
    public void completeMission(int npcId, java.util.List<entities.NPC> npcs) {
        if (npcId >= 1 && npcId <= 9) {
            if (!completedMissions[npcId]) {
                completedMissions[npcId] = true;
                System.out.println("[MissionTracker] Misión " + npcId + " (" + missionNames[npcId] + ") completada!");
                
                // Marcar el NPC como completado si se proporciona la lista de NPCs
                if (npcs != null) {
                    markNPCAsCompleted(npcId, npcs);
                }
                
                // Logica especial para el orden de misiones
                if (npcId == 1) {
                    // Despues de completar misión 1, habilitar misión 9 (tragos) como simultanea
                    tragosCanBeDoneSimultaneously = true;
                    advanceToNextMission();
                } else if (npcId == 9) {
                    // Mision de tragos completada - no afecta el orden principal
                    System.out.println("[MissionTracker] Mision de tragos completada con " + tragosEntregados + "/" + tragosRequeridos + " tragos");
                    // No avanzar en el orden porque esta mision es paralela
                } else {
                    // Para las demas misiones, verificar si es la correcta en el orden
                    if (currentOrderIndex < missionOrder.length && missionOrder[currentOrderIndex] == npcId) {
                        advanceToNextMission();
                    }
                }
            }
        }
    }
    
    private void markNPCAsCompleted(int npcId, java.util.List<entities.NPC> npcs) {
        for (entities.NPC npc : npcs) {
            if (npc.getid() == npcId) {
                npc.setMissionCompleted(true);
                System.out.println("[MissionTracker] NPC " + npcId + " marcado como completado");
                break;
            }
        }
    }
    
    // Nuevo metodo para iniciar la misión de tragos
    public void startTomasMission() {
        if (!tomasMissionStarted) {
            tomasMissionStarted = true;
            tomasMissionActive = true;
            System.out.println("[MissionTracker] Mision de tragos iniciada! Objetivo: " + tragosRequeridos + " tragos");
            
            // Si la mision actual en el orden es la de Tomas (NPC 9), avanzar al siguiente
            if (currentOrderIndex < missionOrder.length && missionOrder[currentOrderIndex] == 9) {
                advanceToNextMission();
            }
        }
    }
    
    // Metodo para entregar un trago a Tomas
    public boolean deliverTrago() {
        return deliverTrago(null);
    }
    
    public boolean deliverTrago(java.util.List<entities.NPC> npcs) {
        if (tomasMissionActive && !completedMissions[9]) {
            tragosEntregados++;
            System.out.println("[MissionTracker] Trago entregado! Progreso: " + tragosEntregados + "/" + tragosRequeridos);
            
            // Verificar si se completo la mision
            if (tragosEntregados >= tragosRequeridos) {
                completeMission(9, npcs); // NPC 9 es Tomás
                tomasMissionActive = false;
                return true; // Misin completada
            }
            return false; // Trago entregado pero mision no completada
        }
        return false; // No se pudo entregar
    }
    
    private void advanceToNextMission() {
        currentOrderIndex++;
        
        // Si la siguiente misión es la de Tomas (NPC 9) y ya esta iniciada, saltarla
        if (currentOrderIndex < missionOrder.length && 
            missionOrder[currentOrderIndex] == 9 && 
            tomasMissionStarted) {
            currentOrderIndex++; // Saltar la mision de Tomás
        }
        
        if (currentOrderIndex < missionOrder.length) {
            currentMissionIndex = missionOrder[currentOrderIndex];
            System.out.println("[MissionTracker] Avanzando a mision: " + currentMissionIndex + " (" + missionNames[currentMissionIndex] + ")");
        } else {
            System.out.println("[MissionTracker] ¡Todas las misiones principales completadas!");
        }
    }
    
    public void failMission(int npcId) {
        if (npcId >= 1 && npcId <= 5) {
            failedMissions++;
            System.out.println("[MissionTracker] Mision " + npcId + " fallida! Fallos: " + failedMissions + "/" + MAX_FAILURES);
        }
    }
    
    public boolean isMissionCompleted(int npcId) {
        if (npcId >= 1 && npcId <= 9) {
            return completedMissions[npcId];
        }
        return false;
    }
    
    public boolean canInteractWithNPC(int npcId) {
        // Si el NPC ya fue completado, siempre se puede volver a hablar con el
        if (completedMissions[npcId]) {
            return true;
        }
        
        // Tomás (NPC 9): Siempre se puede interactuar después de la primera misión
        if (npcId == 9 && tragosCanBeDoneSimultaneously) {
            return true; // Siempre disponible una vez desbloqueado
        }
        
        // Para las demás misiones, verificar el orden pero ignorar NPC 9 en la secuencia
        if (currentOrderIndex < missionOrder.length) {
            int expectedNPC = missionOrder[currentOrderIndex];
            
            // Si el NPC esperado es 9 (Tomas) pero ya se inicio su mision, 
            // saltar al siguiente en el orden
            if (expectedNPC == 9 && tomasMissionStarted) {
                // Avanzar al siguiente en el orden automaticamente
                currentOrderIndex++;
                if (currentOrderIndex < missionOrder.length) {
                    expectedNPC = missionOrder[currentOrderIndex];
                }
            }
            
            return npcId == expectedNPC;
        }
        
        return false;
    }
    
    public int getCurrentMissionNPC() {
        if (currentOrderIndex < missionOrder.length) {
            return missionOrder[currentOrderIndex];
        }
        return -1; // Todas las misiones completadas
    }
    
    public String getCurrentMissionName() {
        int currentNPC = getCurrentMissionNPC();
        if (currentNPC > 0 && currentNPC <= 9) {
            String mainMission = missionNames[currentNPC];
            
            // Si la mision de tragos está activa y no es la mision principal actual, mostrarla
            if (tomasMissionActive && !completedMissions[9] && currentNPC != 9) {
                String tragosProgress = " [Tragos: " + tragosEntregados + "/" + tragosRequeridos + "]";
                return mainMission + " + " + missionNames[9] + tragosProgress;
            } else if (currentNPC == 9 && tomasMissionActive) {
                // Si la mision principal es la de tragos, mostrar solo su progreso
                String tragosProgress = " [" + tragosEntregados + "/" + tragosRequeridos + "]";
                return mainMission + tragosProgress;
            }
            
            return mainMission;
        }
        
        // Si no hay mision principal pero Tomás esta activo
        if (tomasMissionActive && !completedMissions[9]) {
            return missionNames[9] + " [" + tragosEntregados + "/" + tragosRequeridos + "]";
        }
        
        return "Todas las misiones completadas";
    }
    
    public int getFailedMissions() {
        return failedMissions;
    }
    
    public int getFailureCount() {
        return failedMissions;
    }
    
    public boolean isGameOver() {
        return failedMissions >= MAX_FAILURES;
    }
    
    public String getNextMissionText() {
        int currentNPC = getCurrentMissionNPC();
        if (currentNPC > 0 && currentNPC <= 9) {
            String mainMission = missionNames[currentNPC];
            
            // Si la mision de tragos esta activa, mostrarla con progreso
            if (tomasMissionActive && !completedMissions[9]) {
                String tragosProgress = " [" + tragosEntregados + "/" + tragosRequeridos + "]";
                if (currentNPC != 9) {
                    return mainMission + " + " + missionNames[9] + tragosProgress;
                } else {
                    return mainMission + tragosProgress;
                }
            }
            
            return mainMission;
        }
        return "¡Todas las misiones completadas!";
    }
    
    public String getNextMissionRoom() {
        int currentNPC = getCurrentMissionNPC();
        if (currentNPC > 0 && currentNPC <= 9) {
            return missionRooms[currentNPC];
        }
        return "";
    }
    
    public int getCompletedCount() {
        int count = 0;
        for (int i = 1; i <= 9; i++) {
            if (completedMissions[i]) count++;
        }
        return count;
    }
    
    public void draw(Graphics2D g2d, int screenWidth, int screenHeight) {
        draw(g2d, screenWidth, screenHeight, null);
    }
    
    public void draw(Graphics2D g2d, int screenWidth, int screenHeight, levels.Mission3 drinkMission) {
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        // Posicin en la esquina superior izquierda
        int x = 10;
        int y = 10;
        int width = 350; // Aumentado para acomodar texto mas largo
        int height = 140; // Aumentado para asegurar espacio para barra de fallos
        
        // Ajustar altura si la mision de tragos esta activa
        if (tomasMissionActive && !completedMissions[9]) {
            height += 25; // Espacio adicional para la barra de tragos
        }
        
        // Fondo semi-transparente
        g2d.setColor(new Color(0, 0, 0, 180));
        g2d.fillRoundRect(x, y, width, height, 10, 10);
        
        // Borde
        g2d.setColor(new Color(255, 215, 0, 220));
        g2d.drawRoundRect(x, y, width, height, 10, 10);
        
        // Titulo
        g2d.setFont(new Font("Arial", Font.BOLD, 14));
        g2d.setColor(new Color(255, 215, 0));
        g2d.drawString("SIGUIENTE MISIÓN:", x + 10, y + 25);
        
        // Contador de misiones completadas
        g2d.setFont(new Font("Arial", Font.ITALIC, 11));
        g2d.setColor(new Color(200, 200, 200));
        int completed = getCompletedCount();
        g2d.drawString("Progreso: " + completed + "/9", x + width - 120, y + 25);
        
        // Nombre de la misoón
        g2d.setFont(new Font("Arial", Font.BOLD, 12));
        g2d.setColor(Color.WHITE);
        String missionText = getNextMissionText();
        g2d.drawString(missionText, x + 10, y + 50);
        
        // Ubicación de la misin
        g2d.setFont(new Font("Arial", Font.ITALIC, 13));
        g2d.setColor(new Color(150, 200, 255));
        String roomText = getNextMissionRoom();
        if (!roomText.isEmpty()) {
            g2d.drawString(roomText, x + 10, y + 72);
        }
        
        int currentYOffset = 90;
        
        // Barra de progreso de tragos (si esta activa)
        if (tomasMissionActive && !completedMissions[9]) {
            g2d.setFont(new Font("Arial", Font.BOLD, 11));
            g2d.setColor(new Color(100, 255, 100));
            
            // Texto principal con información de cooldown
            String tragosMainText = "Tragos para Tomás:";
            if (drinkMission != null) {
                if (!drinkMission.canTakeDrink()) {
                    long cooldown = drinkMission.getRemainingCooldown();
                    if (cooldown > 0) {
                        tragosMainText += " (Cooldown: " + (cooldown / 1000 + 1) + "s)";
                    }
                } else {
                    tragosMainText += " (¡Listo!)";
                }
            }
            
            g2d.drawString(tragosMainText, x + 10, y + currentYOffset);
            
            // Barra de progreso de tragos
            int tragosBarX = x + 10;
            int tragosBarY = y + currentYOffset + 5;
            int tragosBarWidth = 200; // Aumentado para mostrar mejor información
            int tragosBarHeight = 10;
            
            // Fondo de la barra de tragos
            g2d.setColor(new Color(30, 30, 30));
            g2d.fillRect(tragosBarX, tragosBarY, tragosBarWidth, tragosBarHeight);
            
            // Progreso de tragos
            int tragosProgressWidth = (int)(getTragosProgressPercentage() * tragosBarWidth);
            if (tragosEntregados > 0) {
                g2d.setColor(new Color(100, 255, 100));
                g2d.fillRect(tragosBarX, tragosBarY, tragosProgressWidth, tragosBarHeight);
            }
            
            // Borde de la barra de tragos
            g2d.setColor(Color.WHITE);
            g2d.drawRect(tragosBarX, tragosBarY, tragosBarWidth, tragosBarHeight);
            
            // Texto de progreso de tragos
            g2d.setFont(new Font("Arial", Font.BOLD, 9));
            g2d.setColor(Color.WHITE);
            String tragosText = getTragosProgress();
            int tragosTextWidth = g2d.getFontMetrics().stringWidth(tragosText);
            g2d.drawString(tragosText, tragosBarX + tragosBarWidth / 2 - tragosTextWidth / 2, tragosBarY + 8);
            
            currentYOffset += 25;
        }
        
        // Barra de fallos - posicion fija al final del cartel
        int failureYPosition = y + height - 30; // Posición fija cerca del fondo
        g2d.setFont(new Font("Arial", Font.BOLD, 11));
        g2d.setColor(new Color(255, 100, 100));
        g2d.drawString("Fallos:", x + 10, failureYPosition);
        
        // Dibujar barra de fallos
        int barX = x + 60;
        int barY = failureYPosition - 12;
        int barWidth = 220; // Aumentado para aprovechar el espacio extra
        int barHeight = 12;
        
        // Fondo de la barra
        g2d.setColor(new Color(50, 50, 50));
        g2d.fillRect(barX, barY, barWidth, barHeight);
        
        // Barra de progreso de fallos
        int failWidth = (int)((double)failedMissions / MAX_FAILURES * barWidth);
        if (failedMissions > 0) {
            g2d.setColor(new Color(220, 50, 50));
            g2d.fillRect(barX, barY, failWidth, barHeight);
        }
        
        // Borde de la barra
        g2d.setColor(Color.WHITE);
        g2d.drawRect(barX, barY, barWidth, barHeight);
        
        // Texto de fallos
        g2d.setFont(new Font("Arial", Font.BOLD, 10));
        g2d.setColor(Color.WHITE);
        String failText = failedMissions + "/" + MAX_FAILURES;
        int textWidth = g2d.getFontMetrics().stringWidth(failText);
        g2d.drawString(failText, barX + barWidth / 2 - textWidth / 2, barY + 10);
    }
    
    // Metodos de debugging y estado
    public boolean isTragosAvailable() {
        return tragosCanBeDoneSimultaneously && !completedMissions[9];
    }
    
    public boolean isTomasMissionActive() {
        return tomasMissionActive;
    }
    
    public boolean hasTomasMissionStarted() {
        return tomasMissionStarted;
    }
    
    public int getTragosEntregados() {
        return tragosEntregados;
    }
    
    public int getTragosRequeridos() {
        return tragosRequeridos;
    }
    
    public String getTragosProgress() {
        return tragosEntregados + "/" + tragosRequeridos;
    }
    
    public float getTragosProgressPercentage() {
        return tragosRequeridos > 0 ? (float) tragosEntregados / tragosRequeridos : 0f;
    }
    
    public int getCurrentOrderIndex() {
        return currentOrderIndex;
    }
    
    public int[] getMissionOrder() {
        return missionOrder.clone();
    }
    
    public boolean allMissionsCompleted() {
        return getCompletedCount() == 5;
    }
    
    public void printStatus() {
        System.out.println("=== MISSION TRACKER STATUS ===");
        System.out.println("Current Order Index: " + currentOrderIndex);
        System.out.println("Current Mission NPC: " + getCurrentMissionNPC());
        System.out.println("Tragos Available: " + isTragosAvailable());
        System.out.println("Tomas Mission Started: " + tomasMissionStarted);
        System.out.println("Tomas Mission Active: " + tomasMissionActive);
        if (tomasMissionActive) {
            System.out.println("Tragos Progress: " + getTragosProgress() + " (" + 
                             String.format("%.1f%%", getTragosProgressPercentage() * 100) + ")");
        }
        System.out.println("Completed Missions: " + getCompletedCount() + "/5");
        for (int i = 1; i <= 5; i++) {
            System.out.println("  Mission " + i + " (" + missionNames[i] + "): " + 
                             (completedMissions[i] ? "COMPLETED" : "PENDING"));
        }
        System.out.println("Failed Missions: " + failedMissions + "/" + MAX_FAILURES);
        System.out.println("==============================");
    }
}
