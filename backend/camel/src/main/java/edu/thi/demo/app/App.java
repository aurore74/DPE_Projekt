package edu.thi.demo.app;

import jakarta.jms.ConnectionFactory;
import org.apache.activemq.ActiveMQConnectionFactory;
import org.apache.camel.main.Main;
import edu.thi.demo.jms.InstituteRoutes;
import edu.thi.demo.jms.CarVendorRoutes;

public class App {

	public static void main(String... args) throws Exception {

		App app = new App();
		app.boot();
	}

	public void boot() throws Exception {
		Main main = new Main();

		ConnectionFactory connectionFactory = new ActiveMQConnectionFactory("tcp://broker:61616", "admin", "admin");

		main.bind("connectionFactory", connectionFactory);
		main.configure().addRoutesBuilder(new InstituteRoutes());
		main.configure().addRoutesBuilder(new CarVendorRoutes());

		main.run();
	}
}
