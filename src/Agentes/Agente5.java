package Agentes;

import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.core.AID;
import jade.lang.acl.ACLMessage;

/**
 * Agente5 - Coordinador
 * Recibe:
 * - La demanda (entero) desde Agente3
 * - El plan GA (JSON) desde Agente4
 * Ajusta el plan por demanda y envía el plan final a Agente6
 */
public class Agente5 extends Agent {

    private Integer demanda = null; // llega desde Agente3

    private String jsonGA = null; // llega desde Agente4

    @Override
    protected void setup() {
        System.out.println(getLocalName() + " iniciado (AgenteCoordinador).");

        addBehaviour(new CyclicBehaviour() {
            @Override
            public void action() {

                ACLMessage msg = receive();
                if (msg == null) {
                    block();
                    return;
                }

                String content = msg.getContent().trim();

                // -----------------------
                // 1. Mensaje de demanda
                // -----------------------
                if (content.matches("\\d+")) {
                    demanda = Integer.parseInt(content);
                    System.out.println(getLocalName() +
                            " <- Demanda recibida: " + demanda);
                    verificarYProcesar();
                    return;
                }

                // -----------------------
                // 2. Mensaje del GA
                // -----------------------
                if (content.startsWith("{") && content.contains("x1")) {
                    jsonGA = content;
                    System.out.println(getLocalName() + " <- Plan GA recibido (esperando demanda...)");
                    verificarYProcesar();
                    return;
                }

                System.out.println(getLocalName() +
                        " -> Mensaje desconocido: " + content);
            }
        });
    }

    private void verificarYProcesar() {
        if (demanda != null && jsonGA != null) {
            procesarPlanGA(jsonGA);
            // Opcional: resetear si se espera otro ciclo
            // demanda = null;
            // jsonGA = null;
        }
    }

    private void procesarPlanGA(String json) {
        try {
            String s = json.replaceAll("[{}\\s\"]", "");

            int x1 = 0, x2 = 0, x3 = 0, total = 0;
            double utilidad = 0.0;

            for (String kv : s.split(",")) {
                String[] p = kv.split(":");
                if (p.length < 2)
                    continue;
                switch (p[0]) {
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

            System.out.println(getLocalName() +
                    " <- Plan GA recibido: x1=" + x1 + " x2=" + x2 +
                    " x3=" + x3 + " total=" + total + " utilidad=" + utilidad);

            // ------------------------
            // Ajuste SOLO por demanda
            // ------------------------
            int adjX1 = x1, adjX2 = x2, adjX3 = x3;
            int adjTotal = total;

            if (demanda != null && total > demanda) {

                double ratio = (double) demanda / total;

                adjX1 = (int) Math.round(x1 * ratio);
                adjX2 = (int) Math.round(x2 * ratio);
                adjX3 = (int) Math.round(x3 * ratio);

                adjTotal = adjX1 + adjX2 + adjX3;

                System.out.println(getLocalName() +
                        " -> Recortado por demanda. Nuevo total=" + adjTotal);
            }

            // Utilidad final aproximada (simple)
            double precio = 25;
            double ingreso = adjTotal * precio;

            double utilidadFinal = ingreso; // solo gana por ingresos

            // ------------------------
            // Enviar plan final
            // ------------------------
            String planFinal = String.format(
                    "{\"demanda\": %d, \"x1\": %d, \"x2\": %d, \"x3\": %d, \"total\": %d, \"utilidad\": %.2f}",
                    demanda, adjX1, adjX2, adjX3, adjTotal, utilidadFinal);

            ACLMessage out = new ACLMessage(ACLMessage.INFORM);
            out.addReceiver(new AID("Agente6", AID.ISLOCALNAME));
            out.setContent(planFinal);
            send(out);

            System.out.println(getLocalName() +
                    " -> Plan final enviado a Agente6: " + planFinal);

        } catch (Exception e) {
            System.err.println(getLocalName() +
                    " - Error procesando plan GA: " + e.getMessage());
        }
    }
}
