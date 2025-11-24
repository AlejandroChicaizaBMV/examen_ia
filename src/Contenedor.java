import jade.wrapper.AgentContainer;
import jade.wrapper.StaleProxyException;
import Agentes.*;
import jade.core.Profile;
import jade.core.ProfileImpl;

public class Contenedor {
    AgentContainer agentContainer;

    public void contenedor() {
        jade.core.Runtime runtime = jade.core.Runtime.instance();
        Profile p = new ProfileImpl(null, 1099, null);
        agentContainer = runtime.createMainContainer(p);
        if (agentContainer == null) {
            System.err.println("ERROR FATAL: No se pudo crear el MainContainer (¿Puerto 1099 ocupado?)");
            return;
        }
        agregarAgentes();
    }

    private void agregarAgentes() {
        try {
            agentContainer.createNewAgent("Agente6", Agente6.class.getName(), null).start();
            agentContainer.createNewAgent("Agente5", Agente5.class.getName(), null).start();
            agentContainer.createNewAgent("Agente3", Agente3.class.getName(), null).start();
            agentContainer.createNewAgent("Agente4", Agente4.class.getName(), null).start();
            agentContainer.createNewAgent("Agente2", Agente2.class.getName(), null).start();
            agentContainer.createNewAgent("Agente1", Agente1.class.getName(), null).start();
        } catch (StaleProxyException e) {
            e.printStackTrace();
        }
    }
}
