package com.codingShuffle.yash.module1.introduction;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.stereotype.Component;

// below annotation specifies this class is managed by spring container [ IoC - the bean factory ]  and its object is a bean !!!
@Component
public class  paymentService {


    public void pay() {
        System.out.println( "paying...");
    }






}
