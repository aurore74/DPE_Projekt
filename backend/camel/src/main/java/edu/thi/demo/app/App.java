package edu.thi.demo.app;

// Geschrieben von nit2585 (Niklas Thurner)

import jakarta.jms.ConnectionFactory;
import org.apache.activemq.ActiveMQConnectionFactory;
import org.apache.camel.component.jms.JmsComponent;
import org.apache.camel.main.Main;
import edu.thi.demo.jms.InstituteRoutes;
import edu.thi.demo.jms.CarVendorRoutes;

public class App {

	public static void main(String... args) throws Exception {
 		new App().boot();
	}

	public void boot() throws Exception {
		Main main = new Main();


		ConnectionFactory connectionFactory = new ActiveMQConnectionFactory("tcp://activemq:61616");

		main.bind("jms", JmsComponent.jmsComponentAutoAcknowledge(connectionFactory));

		main.configure().addRoutesBuilder(new InstituteRoutes());
		main.configure().addRoutesBuilder(new CarVendorRoutes());

		main.run();
	}
}
