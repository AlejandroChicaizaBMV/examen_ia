package Agentes;

import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.lang.acl.ACLMessage;

import java.io.FileWriter;
import java.io.IOException;

/**
 * Agente6 - AgenteEjecucion
 * Recibe el plan final desde Agente5 y lo imprime.
 */
public class Agente6 extends Agent {

    @Override
    protected void setup() {
        System.out.println(getLocalName() + " iniciado (AgenteEjecucion). Esperando plan final...");

        addBehaviour(new CyclicBehaviour() {
            @Override
            public void action() {

                ACLMessage msg = receive();
                if (msg == null) {
                    block();
                    return;
                }

                String content = msg.getContent().trim();

                if (content.startsWith("{") && content.contains("demanda")) {
                    imprimirPlan(content);
                    guardarEvidencia(content);
                } else {
                    System.out.println(getLocalName() +
                            " -> Mensaje no reconocido: " + content);
                }
            }
        });
    }

    // -------------------------------------------------
    // Mostrar en consola el plan final en formato claro
    // -------------------------------------------------
    private void imprimirPlan(String json) {
        try {
            String s = json.replaceAll("[{}\\s\"]", "");

            int demanda = 0, x1 = 0, x2 = 0, x3 = 0, total = 0;
            double utilidad = 0.0;

            for (String kv : s.split(",")) {
                String[] p = kv.split(":");
                if (p.length < 2)
                    continue;

                switch (p[0]) {
                    case "demanda":
                        demanda = Integer.parseInt(p[1]);
                        break;
                    case "x1":
                        x1 = Integer.parseInt(p[1]);
                        break;
                    case "x2":
                        x2 = Integer.parseInt(p[1]);
                        break;
                    case "x3":
                        x3 = Integer.parseInt(p[1]);
                        break;
                    case "total":
                        total = Integer.parseInt(p[1]);
                        break;
                    case "utilidad":
                        utilidad = Double.parseDouble(p[1]);
                        break;
                }
            }

            System.out.println("\n==============================================");
            System.out.println("           PLAN FINAL DE PRODUCCIÓN");
            System.out.println("==============================================");
            System.out.println("Demanda esperada:     " + demanda + " unidades");
            System.out.println("----------------------------------------------");
            System.out.println("Producción Línea 1:   " + x1);
            System.out.println("Producción Línea 2:   " + x2);
            System.out.println("Producción Línea 3:   " + x3);
            System.out.println("----------------------------------------------");
            System.out.println("Producción Total:     " + total);
            System.out.println("Utilidad Estimada:    $" + String.format("%.2f", utilidad));
            System.out.println("==============================================\n");

        } catch (Exception e) {
            System.err.println(getLocalName() +
                    " - Error al imprimir plan final: " + e.getMessage());
        }
    }

    // -------------------------------------------------
    // Guardar evidencia del plan final
    // -------------------------------------------------
    private void guardarEvidencia(String content) {
        try (FileWriter fw = new FileWriter("evidencia_plan_final.txt", true)) {
            fw.write(content + System.lineSeparator());
        } catch (IOException e) {
            System.err.println(getLocalName() + " - Error guardando evidencia: " + e.getMessage());
        }
    }
}
