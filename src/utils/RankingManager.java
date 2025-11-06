package utils;

import java.io.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class RankingManager {
    private static final String RANKING_FILE = "/home/santino/Descargas/Arruina__fiestas/ranking.dat";
    private static final int MAX_ENTRIES = 5;
    
    public static class RankingEntry implements Comparable<RankingEntry> {
        private String playerName;
        private int score;
        private String date;
        private int missionsCompleted;
        
        public RankingEntry(String playerName, int score, int missionsCompleted) {
            this.playerName = playerName;
            this.score = score;
            this.missionsCompleted = missionsCompleted;
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
            this.date = LocalDateTime.now().format(formatter);
        }
        
        public RankingEntry(String playerName, int score, String date, int missionsCompleted) {
            this.playerName = playerName;
            this.score = score;
            this.date = date;
            this.missionsCompleted = missionsCompleted;
        }
        
        public String getPlayerName() { return playerName; }
        public int getScore() { return score; }
        public String getDate() { return date; }
        public int getMissionsCompleted() { return missionsCompleted; }
        
        @Override
        public int compareTo(RankingEntry other) {
            return Integer.compare(other.score, this.score);
        }
        
        public String toFileString() {
            return playerName + ";" + score + ";" + date + ";" + missionsCompleted;
        }
        
        public static RankingEntry fromFileString(String line) {
            String[] parts = line.split(";");
            if (parts.length >= 4) {
                return new RankingEntry(parts[0], Integer.parseInt(parts[1]), parts[2], Integer.parseInt(parts[3]));
            }
            return null;
        }
    }
    
    public static List<RankingEntry> loadRanking() {
        List<RankingEntry> ranking = new ArrayList<>();
        File file = new File(RANKING_FILE);
        
        if (!file.exists()) {
            ranking.add(new RankingEntry("Jugador1", 5000, "20/10/2025 10:30", 4));
            ranking.add(new RankingEntry("Jugador2", 4200, "19/10/2025 15:45", 3));
            ranking.add(new RankingEntry("Jugador3", 3800, "18/10/2025 20:12", 3));
            ranking.add(new RankingEntry("Jugador4", 3100, "17/10/2025 14:22", 2));
            ranking.add(new RankingEntry("Jugador5", 2500, "16/10/2025 11:05", 2));
            saveRanking(ranking);
            return ranking;
        }
        
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                RankingEntry entry = RankingEntry.fromFileString(line);
                if (entry != null) {
                    ranking.add(entry);
                }
            }
        } catch (IOException e) {
            System.err.println("Error al cargar el ranking: " + e.getMessage());
        }
        
        Collections.sort(ranking);
        return ranking;
    }
    
    public static void saveRanking(List<RankingEntry> ranking) {
        System.out.println("Guardando ranking en: " + RANKING_FILE);
        
        File file = new File(RANKING_FILE);
        file.getParentFile().mkdirs();
        
        Collections.sort(ranking);
        
        if (ranking.size() > MAX_ENTRIES) {
            ranking = ranking.subList(0, MAX_ENTRIES);
        }
        
        try (PrintWriter pw = new PrintWriter(new FileWriter(file))) {
            System.out.println("Guardando " + ranking.size() + " entradas:");
            for (RankingEntry entry : ranking) {
                String line = entry.toFileString();
                pw.println(line);
                System.out.println("  -> " + line);
            }
            pw.flush(); // Asegurarnos que se escriba inmediatamente
            System.out.println("Ranking guardado exitosamente");
        } catch (IOException e) {
            System.err.println("Error al guardar el ranking: " + e.getMessage());
            e.printStackTrace(); // Imprimir stack trace completo
        }
    }
    
    public static boolean addScore(String playerName, int score, int missionsCompleted) {
        System.out.println("\nAgregando nueva puntuación:");
        System.out.println("Jugador: " + playerName);
        System.out.println("Puntuación: " + score);
        System.out.println("Misiones completadas: " + missionsCompleted);
        
        List<RankingEntry> ranking = loadRanking();
        System.out.println("Ranking cargado: " + ranking.size() + " entradas");
        
        // Si es un nuevo juego y el archivo no existía, no usar los datos de ejemplo
        if (ranking.size() == 5 && 
            ranking.get(0).getPlayerName().equals("Jugador1") &&
            ranking.get(1).getPlayerName().equals("Jugador2")) {
            ranking.clear();
        }
        
        RankingEntry newEntry = new RankingEntry(playerName, score, missionsCompleted);
        ranking.add(newEntry);
        System.out.println("Nueva entrada agregada");
        
        saveRanking(ranking);
        
        // Retorna true si la puntuacion quedó en el top 5
        ranking = loadRanking();
        boolean isInTop5 = false;
        int position = 1;
        for (RankingEntry entry : ranking) {
            if (entry.getPlayerName().equals(playerName) && 
                entry.getScore() == score && 
                entry.getDate().equals(newEntry.getDate())) {
                isInTop5 = position <= MAX_ENTRIES;
                System.out.println("Jugador quedó en posición: " + position);
                break;
            }
            position++;
        }
        return isInTop5;
    }
    
    public static int getPlayerRank(String playerName, int score) {
        List<RankingEntry> ranking = loadRanking();
        for (int i = 0; i < ranking.size(); i++) {
            if (ranking.get(i).getPlayerName().equals(playerName) && 
                ranking.get(i).getScore() == score) {
                return i + 1; // Posicion (1-indexed)
            }
        }
        return -1; // No esta en el ranking
    }
}
