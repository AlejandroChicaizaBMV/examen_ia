package Agentes;

import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.core.AID;
import jade.lang.acl.ACLMessage;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.IOException;

public class Agente3 extends Agent {
    @Override
    protected void setup() {
        System.out.println(getLocalName() + " iniciado (AgenteDemandaLLM). Esperando inventario de Agente1.");
        addBehaviour(new Comportamiento());
    }

    private class Comportamiento extends CyclicBehaviour {

        private final int[] historico = { 220, 245, 260, 230, 250, 275 };

        @Override
        public void action() {
            ACLMessage msg = receive();
            if (msg != null) {
                String content = msg.getContent();
                System.out.println(getLocalName() + " <- Recibido de Agente1: " + content);

                // parse JSON simple (sin librería) para extraer stock y materiaPrima
                double materiaPrima = 0;
                int stock = 0;
                try {
                    String s = content.replaceAll("[{}\\s\"]", "");
                    for (String kv : s.split(",")) {
                        String[] parts = kv.split(":");
                        if (parts[0].equals("materiaPrima"))
                            materiaPrima = Double.parseDouble(parts[1]);
                        if (parts[0].equals("stock"))
                            stock = Integer.parseInt(parts[1]);
                    }
                } catch (Exception e) {
                    System.err.println("Parse inventario falló: " + e.getMessage());
                }

                String prompt = construirPrompt(historico, stock, materiaPrima, "Martes");

                String respuesta = ejecutarScriptPython(prompt);
                if (respuesta == null || respuesta.isEmpty()) {
                    System.err.println("No se obtuvo respuesta de OLLAMA.");
                    block(2000);
                    return;
                }

                // Extraer número entero de la respuesta (buscar primer entero)
                int demanda = parseEnteroDeTexto(respuesta);
                if (demanda < 0) {
                    System.err.println("No se pudo extraer número entero de la respuesta: " + respuesta);
                    block(2000);
                    return;
                }

                // Enviar demanda a Agente5 (Coordinador)
                ACLMessage toCoordinator = new ACLMessage(ACLMessage.INFORM);
                toCoordinator.addReceiver(new AID("Agente5", AID.ISLOCALNAME));
                toCoordinator.setContent(String.valueOf(demanda));
                send(toCoordinator);

                System.out.println(getLocalName() + " -> Predicción de demanda enviada: " + demanda);
            } else {
                block();
            }
        }

        private String construirPrompt(int[] hist, int stock, double materiaPrima, String dia) {
            StringBuilder sb = new StringBuilder();
            sb.append("Eres un modelo que predice demanda diaria en kg.\n");
            sb.append("Histórico (lunes a sábado): [");
            for (int i = 0; i < hist.length; i++) {
                sb.append(hist[i]);
                if (i < hist.length - 1)
                    sb.append(", ");
            }
            sb.append("]\n");
            sb.append("Inventario actual (unidades): ").append(stock).append("\n");
            sb.append("Materia prima disponible (kg): ").append(String.format("%.2f", materiaPrima)).append("\n");
            sb.append("Día de la semana: ").append(dia).append("\n");
            sb.append("Predice la demanda esperada para mañana. Devuélvela SOLO como un número entero.");
            return sb.toString();
        }

        private String ejecutarScriptPython(String prompt) {
            StringBuilder output = new StringBuilder();

            try {
                String pythonExecutable = "./.env/Scripts/python.exe";

                String scriptPath = "ollama_gateway.py";

                // Creamos el comando completo
                String[] command = { pythonExecutable, scriptPath, prompt };

                // Iniciamos el proceso
                Process p = Runtime.getRuntime().exec(command);

                // 3. Captura la Salida Estándar (stdout)
                // Esta es la respuesta que el script de Python imprime con
                // 'print(respuesta_ia)'
                BufferedReader reader = new BufferedReader(new InputStreamReader(p.getInputStream()));
                String line;
                while ((line = reader.readLine()) != null) {
                    output.append(line).append("\n");
                }

                // Captura la Salida de Error (stderr) para depuración
                // Esto capturará los errores (como los de conexión a Ollama)
                BufferedReader errorReader = new BufferedReader(new InputStreamReader(p.getErrorStream()));
                String errorLine;
                while ((errorLine = errorReader.readLine()) != null) {
                    System.err.println("PYTHON ERROR (stderr): " + errorLine);
                }

                // Esperamos a que el proceso termine y obtenemos el código de salida
                int exitVal = p.waitFor();
                if (exitVal != 0) {
                    System.err.println("El script Python terminó con código de error: " + exitVal);
                    return null; // Falló la ejecución del script
                }

            } catch (IOException e) {
                System.err.println(
                        "Error de I/O al ejecutar el comando (¿Ruta de Python/Script incorrecta?): " + e.getMessage());
                return null;
            } catch (InterruptedException e) {
                System.err.println("El proceso de Python fue interrumpido.");
                Thread.currentThread().interrupt();
                return null;
            }

            // 4. Retorna el texto capturado
            return output.toString().trim();
        }

        private int parseEnteroDeTexto(String t) {
            // Buscar primer bloque de dígitos
            java.util.regex.Matcher m = java.util.regex.Pattern.compile("(\\d+)").matcher(t);
            if (m.find()) {
                try {
                    return Integer.parseInt(m.group(1));
                } catch (NumberFormatException e) {
                    return -1;
                }
            }
            return -1;
        }
    }
}
