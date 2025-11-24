package Agentes;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Random;

import jade.core.AID;
import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.core.behaviours.OneShotBehaviour;
import jade.lang.acl.ACLMessage;

//Agente Iterativo ----> Agente3
public class Agente1 extends Agent {

    protected void setup() {
        System.out.println("---Agente1 Iniciado---");
        addBehaviour(new Comportamiento());
    }

    class Comportamiento extends OneShotBehaviour {

        @Override
        public void action() {
            Random rnd = new Random();

            float materiaPrima = 300 + rnd.nextFloat() * 300;
            int stock = 100 + rnd.nextInt(301);

            String content = String.format(
                    "{\"materiaPrima\": %.2f, \"stock\": %d}",
                    materiaPrima, stock);

            ACLMessage msg = new ACLMessage(ACLMessage.INFORM);
            msg.addReceiver(new AID("Agente3", AID.ISLOCALNAME));
            msg.setContent(content);
            send(msg);

            System.out.println(getLocalName() + " -> Enviado inventario a Agente3: " + content);
        }

    }
}