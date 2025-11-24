package Agentes;

import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.core.AID;
import jade.lang.acl.ACLMessage;

// JGAP imports
import org.jgap.*;
import org.jgap.impl.*;

public class Agente4 extends Agent {

    // Variables que llegan desde Agente2
    private int capL1 = -1, capL2 = -1, capL3 = -1;
    private int horas = -1;

    // Parámetros del PDF
    private final double precio = 25;
    private final double costoMaquinaHora = 8;
    private final double costoOperarioHora = 6;
    private final double mpPorUnidad = 1.2; // materia prima necesaria

    @Override
    protected void setup() {
        System.out.println(getLocalName() + " iniciado (AgenteOptimizadorGA).");

        addBehaviour(new CyclicBehaviour() {
            @Override
            public void action() {

                ACLMessage msg = receive();
                if (msg == null) {
                    block();
                    return;
                }

                String contenido = msg.getContent().trim();

                // ----------------------
                // 1. DATOS DESDE AGENTE2
                // ----------------------
                if (contenido.startsWith("{")) {
                    procesarRecursos(contenido);
                }

                // Si YA tengo recursos → correr GA
                if (capL1 > 0 && capL2 > 0 && capL3 > 0 && horas > 0) {
                    ejecutarGA();
                }
            }
        });
    }

    // ================================================================
    // Procesa el JSON de recursos enviado por Agente2
    // ================================================================
    private void procesarRecursos(String json) {

        json = json.replaceAll("[{}\\s\"]", "");
        String[] partes = json.split(",");

        for (String kv : partes) {
            String[] p = kv.split(":");
            String key = p[0];
            String val = p[1];

            switch (key) {
                case "L1":
                    capL1 = Integer.parseInt(val);
                    break;
                case "L2":
                    capL2 = Integer.parseInt(val);
                    break;
                case "L3":
                    capL3 = Integer.parseInt(val);
                    break;
                case "horas":
                    horas = Integer.parseInt(val);
                    break;
            }
        }

        System.out.println(getLocalName() + " <- Recursos recibidos: L1=" + capL1 +
                " L2=" + capL2 + " L3=" + capL3 + " Horas=" + horas);
    }

    // ================================================================
    // Ejecuta el Algoritmo Genético basado en JGAP
    // ================================================================
    private void ejecutarGA() {
        System.out.println(getLocalName() + " ---> Ejecutando Algoritmo Genético...");

        try {
            int max1 = capL1 * horas;
            int max2 = capL2 * horas;
            int max3 = capL3 * horas;

            Configuration.reset();
            Configuration conf = new DefaultConfiguration();
            conf.setPreservFittestIndividual(true);
            conf.setPopulationSize(70);

            // Cromosoma de 3 genes (x1,x2,x3)
            Gene[] genes = new Gene[3];
            genes[0] = new IntegerGene(conf, 0, max1);
            genes[1] = new IntegerGene(conf, 0, max2);
            genes[2] = new IntegerGene(conf, 0, max3);

            IChromosome sample = new Chromosome(conf, genes);
            conf.setSampleChromosome(sample);

            // -------------------------------
            // FUNCIÓN DE FITNESS DEL EXAMEN
            // -------------------------------
            conf.setFitnessFunction(new FitnessFunction() {
                @Override
                protected double evaluate(IChromosome crom) {

                    int x1 = (Integer) crom.getGene(0).getAllele();
                    int x2 = (Integer) crom.getGene(1).getAllele();
                    int x3 = (Integer) crom.getGene(2).getAllele();

                    int total = x1 + x2 + x3;

                    // C_maquina = 8 * sum(xi/cap)
                    // C_personal = 6 * sum(xi/cap)
                    // Ganancia = 25 * total - C_maquina - C_personal

                    double horasEquiv = (double) x1 / capL1 +
                            (double) x2 / capL2 +
                            (double) x3 / capL3;

                    double costoMaq = 8 * horasEquiv;
                    double costoPers = 6 * horasEquiv;

                    double ganancia = (25 * total) - costoMaq - costoPers;

                    // JGAP requiere fitness positivo
                    return Math.max(1.0d, ganancia);
                }
            });

            // Evolución GA
            Genotype poblacion = Genotype.randomInitialGenotype(conf);
            for (int i = 0; i < 80; i++) {
                poblacion.evolve();
            }

            IChromosome mejor = poblacion.getFittestChromosome();
            int bx1 = (Integer) mejor.getGene(0).getAllele();
            int bx2 = (Integer) mejor.getGene(1).getAllele();
            int bx3 = (Integer) mejor.getGene(2).getAllele();

            int total = bx1 + bx2 + bx3;

            double ingreso = precio * total;
            double horasEquiv = (double) bx1 / capL1 + (double) bx2 / capL2 + (double) bx3 / capL3;
            double costoMaq = costoMaquinaHora * horasEquiv;
            double costoPers = costoOperarioHora * horasEquiv;
            double utilidad = ingreso - costoMaq - costoPers;

            // Enviar a Agente5
            String plan = String.format(
                    "{\"x1\":%d,\"x2\":%d,\"x3\":%d,\"total\":%d,\"utilidad\":%.2f}",
                    bx1, bx2, bx3, total, utilidad);

            ACLMessage out = new ACLMessage(ACLMessage.INFORM);
            out.addReceiver(new AID("Agente5", AID.ISLOCALNAME));
            out.setContent(plan);
            send(out);

            System.out.println(getLocalName() + " -> Resultado GA enviado: " + plan);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
