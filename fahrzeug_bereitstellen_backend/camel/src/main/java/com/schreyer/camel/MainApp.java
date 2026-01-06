// Autor: Lorenz Schreyer (los5649)
// Teile aus den Vorlesungsfolien entnommen

package com.schreyer.camel;

import jakarta.jms.ConnectionFactory;
import org.apache.activemq.ActiveMQConnectionFactory;
import org.apache.camel.component.jms.JmsComponent;
import org.apache.camel.main.Main;



/**
 * A Camel Application
 */
public class MainApp {
    private Main main;

    /**
     * A main() so we can easily run these routing rules in our IDE
     */
    public static void main(String... args) throws Exception {

        MainApp mainApp = new MainApp();
        mainApp.boot();
    }

    public void boot() throws Exception {
        main = new Main();

        ConnectionFactory connectionFactory = new ActiveMQConnectionFactory("tcp://activemq:61616");

        main.bind("jms", JmsComponent.jmsComponentAutoAcknowledge(connectionFactory));
        main.configure().addRoutesBuilder(new BehoerdeRoute());

        System.out.println("Starting Camel...");
        main.run();
    }

}

