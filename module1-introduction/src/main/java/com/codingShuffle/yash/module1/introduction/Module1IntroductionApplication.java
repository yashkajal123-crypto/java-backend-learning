package com.codingShuffle.yash.module1.introduction;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;


@SpringBootApplication
public class Module1IntroductionApplication implements CommandLineRunner {

	// bean is injected to this code if exists in spring container  and its method is used here without created instance of it separately
	// this annotation specifies to start the dependency injection framework for above task++++
 	@Autowired
	paymentService paymentServiceObj ;

	@Autowired
	paymentService paymentServiceObj2 ;



	public static void main(String[] args) {
		SpringApplication.run(Module1IntroductionApplication.class, args);

		// this is a traditional way to create an object . inside the main method always .........
		//	paymentService paymentServiceObj = new paymentService() ;
		// paymentServiceObj.pay() ;
	}



	// bean scope is singleton by default
	// bean is instantiated by spring only and are actually the java objects only.
	// only invoked when application is run on any server like tomcat here
	@Override
	public void run(String... args) throws Exception {

		// this shows that bean scope is singleton by default -> when bean scope is singleton else it prints different
		System.out.println(paymentServiceObj.hashCode() ) ;
		System.out.println(paymentServiceObj2.hashCode() ) ;



		// both object belongs to same bean class
		paymentServiceObj.pay() ;
		paymentServiceObj2.pay() ;
	}


	// this method is used to invoke just after bean is created
	@PostConstruct
	public void afterinit() {
		System.out.println( " before paying ...");
	}

	// this method is used to invoke just before a bean is destroyed or when application stop run on any server
	@PreDestroy
	public void beforedisrtoy() {
		System.out.println( "after payment is done ... ");
	}

}
