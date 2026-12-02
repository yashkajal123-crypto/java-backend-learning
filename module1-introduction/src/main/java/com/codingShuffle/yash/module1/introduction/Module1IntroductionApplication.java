package com.codingShuffle.yash.module1.introduction;


import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.HashMap;
import java.util.Map;


@SpringBootApplication
public class Module1IntroductionApplication implements CommandLineRunner {

//	// DI is done here -> of primary bean as more than one class implements that interface !!
//	// Field  dependency injection is done here !!
//	//	@Autowired  // it is optional in constructor di case
//	final NotificationService NotificationserviceObj ;
//
//
//	// this is Constructor based dependency injection type [ most recommend manner ]
//	// qualifier specifies which bean is instantiated when multiple bean is created on same type [ interface ]
//	//	public Module1IntroductionApplication(
//	//			@Qualifier("emailnotif") NotificationService NotificationserviceObj ) {
//	//		this.NotificationserviceObj = NotificationserviceObj ;                        // initialization done here inside of constructor always
//	//	}
//
//
//	// when we use application.properties -> to identify which bean is called here
//	public Module1IntroductionApplication(
//			 NotificationService NotificationserviceObj ) {
//		this.NotificationserviceObj = NotificationserviceObj ;                        // initialization done here inside of constructor always
//	}


	Map< String , NotificationService > notificationserviceMap = new HashMap<>() ;

	// Constructor Injection: Spring automatically populates this map with all NotificationService beans
	public Module1IntroductionApplication(Map<String, NotificationService> notificationserviceMap) {
		this.notificationserviceMap = notificationserviceMap;
	}


	public static void main(String[] args) {
		SpringApplication.run(Module1IntroductionApplication.class, args);;
	}


	@Override
	public void run(String ... args) throws Exception {

		// this is tight coupled code ....
//			NotificationService NotificationserviceObj = new EmailNotificationService();
//			NotificationserviceObj.send("hello! ");
//
//			NotificationService NotificationserviceObj1 = new SmsNotificationService();
//			NotificationserviceObj1.send("hello! ");



		// loose coupling implementation using the dependency injection manner
		// particulary we use here -> FIELD DI type -> that is not ideal for production purposes
//		NotificationserviceObj.send("hello ! ");



		// map implementation to get all beans instances at once
		// Loop through all injected beans and call their send() method
		for( var notificationservice: notificationserviceMap.entrySet()) {
			System.out.println( notificationservice.getKey());
			notificationservice.getValue().send("hello!" ) ;
		}

	}



}
