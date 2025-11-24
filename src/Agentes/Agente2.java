package Agentes;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.concurrent.CyclicBarrier;

import jade.core.AID;
import jade.core.Agent;
import jade.core.behaviours.Behaviour;
import jade.core.behaviours.CyclicBehaviour;
import jade.core.behaviours.OneShotBehaviour;
import jade.lang.acl.ACLMessage;

//Agente Recursos ---> Agente4
public class Agente2 extends Agent {
    @Override
    protected void setup() {
        System.out.println("---Agente2 Iniciado---");
        addBehaviour(new Comportamiento());
    }

    class Comportamiento extends OneShotBehaviour {
        @Override
        public void action() {

            int L1 = 12;
            int L2 = 18;
            int L3 = 15;
            int horas = 8;

            String contenido = String.format(
                    "{\"L1\": %d, \"L2\": %d, \"L3\": %d, \"horas\": %d}",
                    L1, L2, L3, horas);

            ACLMessage msg = new ACLMessage(ACLMessage.INFORM);
            msg.addReceiver(new AID("Agente4", AID.ISLOCALNAME));
            msg.setContent(contenido);
            send(msg);

            System.out.println(getLocalName() + " -> Enviado recursos a Agente4: " + contenido);
        }

    }
}
