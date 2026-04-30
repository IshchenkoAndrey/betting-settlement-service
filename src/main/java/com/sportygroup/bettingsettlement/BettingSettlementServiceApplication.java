package com.sportygroup.bettingsettlement;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class BettingSettlementServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(BettingSettlementServiceApplication.class, args);
	}

}
