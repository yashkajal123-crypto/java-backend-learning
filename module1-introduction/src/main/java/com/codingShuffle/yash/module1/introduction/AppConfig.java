package com.codingShuffle.yash.module1.introduction;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Scope;


// the below annotation is used to tell  Spring: "Look inside this class when the app starts to find tools (objects) you need to create and manage."
@Configuration
public class AppConfig {

    // Tells Spring: "Create this paymentService object once, keep it in your storage (Spring Container), and give it to any class that asks for it."
    // scope == prototype means ; each time bean is injected using autowired annotation new bean is created for each new object creation by spring container
    @Bean
//    @Scope("prototype")       // by default it is singleton
//    @Scope("request")        // used for http request only
     public paymentService paymentService() {

        // add more logic here if needed


        // Creates the actual object so we don't have to write 'new paymentService()' in other files
        return new paymentService() ;
    }
}