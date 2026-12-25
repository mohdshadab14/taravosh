package com.sha.taravosh;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = {"com.sha.taravosh", "com.cod_cp"})
public class TaravoshApplication {

	public static void main(String[] args) {
		SpringApplication.run(TaravoshApplication.class, args);
	}

}
