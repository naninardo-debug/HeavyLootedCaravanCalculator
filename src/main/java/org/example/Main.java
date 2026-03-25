package org.example;

import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

public class Main {

    // Valor hardcodeado para el límite diario por persona
    public static double MAX_LIMIT_MAT_DAY = 100.0;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.print("Ingrese la cantidad total de materiales recaudados en la semana: ");
        double totalWeeklyMaterials;
        try {
            totalWeeklyMaterials = Double.parseDouble(scanner.nextLine());
        } catch (NumberFormatException e) {
            System.out.println("Valor inválido. Se usará 0.");
            totalWeeklyMaterials = 0.0;
        }

        double dailyMaterials = totalWeeklyMaterials / 7.0;
        MAX_LIMIT_MAT_DAY = dailyMaterials / 2;
        Map<String, Participant> participants = new HashMap<>();
        double clanMaterials = 0.0;

        for (int day = 1; day <= 7; day++) {
            System.out.println("\n--- Día " + day + " ---");
            System.out.print("¿Cuántas personas participaron en el día " + day + "?: ");
            int numParticipants;
            try {
                numParticipants = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                numParticipants = 0;
            }

            Map<String, ParticipationType> dailyParticipations = new HashMap<>();

            for (int p = 0; p < numParticipants; p++) {
                System.out.print("Nombre del participante " + (p + 1) + ": ");
                String name = scanner.nextLine().trim();

                System.out.println("Tipo de participación de " + name + ":");
                System.out.println("1 - Conquista (1 punto)");
                System.out.println("2 - Conquista PVE (0.5 puntos)");
                System.out.println("3 - Defensa (1/24 puntos)");
                System.out.print("Opción (1/2/3): ");

                int option;
                try {
                    option = Integer.parseInt(scanner.nextLine());
                } catch (NumberFormatException e) {
                    option = 3; // Default to the least points
                }

                ParticipationType type;
                if (option == 1) {
                    type = ParticipationType.CONQUEST;
                } else if (option == 2) {
                    type = ParticipationType.CONQUEST_PVE;
                } else {
                    type = ParticipationType.DEFENSE;
                }

                dailyParticipations.put(name, type);

                participants.putIfAbsent(name, new Participant(name));
            }

            // Distribute materials for the day
            if (numParticipants > 0) {
                double baseShare = MAX_LIMIT_MAT_DAY / numParticipants;

                double distributedThisDay = 0.0;
                double accumulatedLeftovers = 0.0;
                int conquestCount = 0;

                // Primera pasada: Distribuir a PVE y DEFENSE, recolectando sobrantes
                for (Map.Entry<String, ParticipationType> entry : dailyParticipations.entrySet()) {
                    ParticipationType type = entry.getValue();
                    if (type == ParticipationType.CONQUEST) {
                        conquestCount++;
                    } else {
                        double share = 0.0;
                        if (type == ParticipationType.CONQUEST_PVE) {
                            share = baseShare * 0.5;
                        } else if (type == ParticipationType.DEFENSE) {
                            share = baseShare * (1.0 / 24.0);
                        }
                        participants.get(entry.getKey()).addMaterials(share);
                        distributedThisDay += share;
                        accumulatedLeftovers += (baseShare - share);
                    }
                }

                // Segunda pasada: Distribuir bases + sobrantes a los CONQUEST
                if (conquestCount > 0) {
                    double sharePerConquest = baseShare + (accumulatedLeftovers / conquestCount);
                    for (Map.Entry<String, ParticipationType> entry : dailyParticipations.entrySet()) {
                        if (entry.getValue() == ParticipationType.CONQUEST) {
                            participants.get(entry.getKey()).addMaterials(sharePerConquest);
                            distributedThisDay += sharePerConquest;
                        }
                    }
                }

                // Remainder of the day goes to the clan
                clanMaterials += (dailyMaterials - distributedThisDay);
            } else {
                // If nobody participated on this day, all daily materials go to the clan
                clanMaterials += dailyMaterials;
            }
        }

        // Output results
        System.out.println("\n=== RESULTADOS ===");
        System.out.println("Materiales sobrantes para el Clan: " + String.format("%.2f", clanMaterials));
        System.out.println("Repartición por participante:");
        for (Participant p : participants.values()) {
            System.out.println("- " + p.getName() + ": " + String.format("%.2f", p.getTotalMaterials()));
        }

        scanner.close();
    }
}