package org.example;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertTrue;

class MainTest {

    private final InputStream standardIn = System.in;
    private final PrintStream standardOut = System.out;
    private ByteArrayOutputStream outputStreamCaptor;

    @BeforeEach
    public void setUp() {
        outputStreamCaptor = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outputStreamCaptor));
    }

    @AfterEach
    public void tearDown() {
        System.setIn(standardIn);
        System.setOut(standardOut);
    }

    static class ParticipantWrapper {
        Participant participant;
        ParticipationType participationType;

        ParticipantWrapper(String name, ParticipationType type) {
            this.participant = new Participant(name);
            this.participationType = type;
        }
    }

    static class Day {
        int num;
        List<ParticipantWrapper> participants;

        Day(int num, List<ParticipantWrapper> participants) {
            this.num = num;
            this.participants = participants;
        }
    }

    static String formInputSetData(Day day) {
        if (day == null || day.participants == null || day.participants.isEmpty()) {
            return "0\n"; // 0 personas participaron este día
        }

        StringBuilder builder = new StringBuilder();
        builder.append(day.participants.size()).append("\n"); // Cantidad de personas

        for (ParticipantWrapper pw : day.participants) {
            builder.append(pw.participant.getName()).append("\n");

            // Map ParticipationType to the console option (1, 2, or 3)
            int option = 3;
            if (pw.participationType == ParticipationType.CONQUEST) {
                option = 1;
            } else if (pw.participationType == ParticipationType.CONQUEST_PVE) {
                option = 2;
            }
            builder.append(option).append("\n");
        }

        return builder.toString();
    }

    static String generateFullInput(double weeklyMaterials, List<Day> days) {
        StringBuilder input = new StringBuilder();
        input.append(weeklyMaterials).append("\n"); // Ingreso total de materiales semanales

        // Loop for exactly 7 days
        for (int i = 1; i <= 7; i++) {
            final int currentDay = i;
            Day dayObj = days.stream().filter(d -> d.num == currentDay).findFirst().orElse(null);
            input.append(formInputSetData(dayObj));
        }
        return input.toString();
    }

    /**
     * Proveedor de argumentos para la prueba parametrizada.
     * Retorna un Stream de configuraciones: Input Simulado, Mapa de Esperados por
     * Participante, Material del Clan
     */
    static Stream<Arguments> provideScenarios() {
        return Stream.of(
                /*
                 * El primer dia al ser n de material se divide entre dos por el
                 * MAX_LIMIT_MAT_DAY,
                 * de esa mitad se repartira en funcion del tipo de participacion que han hecho
                 * ese dia
                 * y del numero de personas que han participado.
                 * Si es CONQUEST, obtiene el importe completo de la reparticion (1/1), si es
                 * CONQUEST_PVE
                 * obtiene la mitad del importe (1/2), si es DEFENSE obtiene una 1/24 parte de
                 * la participacion.
                 */
                // Escenario 1: Distribución básica con límites (2 participantes el primer día)
                Arguments.of(
                        generateFullInput(7000.0, List.of(
                                new Day(1, List.of(
                                        new ParticipantWrapper("User1", ParticipationType.CONQUEST),
                                        new ParticipantWrapper("User2", ParticipationType.CONQUEST_PVE))))),
                        Map.of("User1", 375.0, "User2", 125.0),
                        6500.0),

                // Escenario 2: Distribución básica con límites (2 participantes el primer día)
                Arguments.of(
                        generateFullInput(7000.0, List.of(
                                new Day(1, List.of(
                                        new ParticipantWrapper("User1", ParticipationType.CONQUEST),
                                        new ParticipantWrapper("User2", ParticipationType.DEFENSE))))),
                        Map.of("User1", 489.58, "User2", 10.42),
                        6500.0),

                // Escenario 2: Nadie participa, todo va al clan
                Arguments.of(
                        generateFullInput(7000.0, List.of()),
                        Map.of(),
                        7000.0),

                // Escenario 3: Múltiples días de recolección
                Arguments.of(
                        generateFullInput(700.0, List.of(
                                new Day(1, List.of(
                                        new ParticipantWrapper("U1", ParticipationType.DEFENSE))),
                                new Day(2, List.of(
                                        new ParticipantWrapper("U1", ParticipationType.CONQUEST),
                                        new ParticipantWrapper("U2", ParticipationType.CONQUEST))))),
                        Map.of("U1", 27.08, "U2", 25.0),
                        647.92));
    }

    @ParameterizedTest(name = "Test {index} con input simulado configurado")
    @MethodSource("provideScenarios")
    void testMainScenarios(String simulatedInput, Map<String, Double> expectedParticipants, double expectedClan) {
        System.setIn(new ByteArrayInputStream(simulatedInput.getBytes()));

        outputStreamCaptor.reset();
        Main.main(new String[] {});

        String output = outputStreamCaptor.toString();

        for (Map.Entry<String, Double> entry : expectedParticipants.entrySet()) {
            String valComma = String.format("%.2f", entry.getValue());
            String valDot = String.format("%.2f", entry.getValue()).replace(',', '.');

            boolean found = output.contains(entry.getKey() + ": " + valComma) ||
                    output.contains(entry.getKey() + ": " + valDot);

            assertTrue(found, "No se encontró el resultado esperado para " + entry.getKey() +
                    " (Esperado: " + entry.getValue() + ").\nOutput completo:\n" + output);
        }

        String clanComma = String.format("%.2f", expectedClan);
        String clanDot = String.format("%.2f", expectedClan).replace(',', '.');
        boolean foundClan = output.contains("para el Clan: " + clanComma) ||
                output.contains("para el Clan: " + clanDot);

        assertTrue(foundClan, "No se encontró el material esperado para el Clan (Esperado: " + expectedClan
                + ").\nOutput completo:\n" + output);
    }
}
