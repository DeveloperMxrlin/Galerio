package mxrlin.galerio;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

@SpringBootApplication
public class GalerioServerApplication {

	private static final Logger logger = LoggerFactory.getLogger(GalerioServerApplication.class);

	public static void main(String[] args) {
		SpringApplication application = new SpringApplication(GalerioServerApplication.class);
		ConfigurableApplicationContext context = application.run(args);

		String port = context.getEnvironment().getProperty("server.port");
		logger.info("Backend server started at port " + port);
	}

}
