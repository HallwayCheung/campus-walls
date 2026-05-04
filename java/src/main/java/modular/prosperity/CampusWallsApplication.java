package modular.prosperity;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
//@ComponentScan({"springfox.documentation.schema"})
public class CampusWallsApplication {

	public static void main(String[] args) {
		SpringApplication.run(CampusWallsApplication.class, args);
	}

}
