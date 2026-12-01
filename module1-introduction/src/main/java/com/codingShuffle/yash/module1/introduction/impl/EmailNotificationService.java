package com.codingShuffle.yash.module1.introduction.impl;

import com.codingShuffle.yash.module1.introduction.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;


// primary bean  is called when more than one bean is called or injected using same object created !!
//@Primary

@Component
@Qualifier("emailnotif")           // qualifier is used to identify which bean is instantiated when same type [ class or interface ]  creates more than one bean !!!
//@ConditionalOnProperty( name = "notification.type" , havingValue = "email")
public class EmailNotificationService implements NotificationService {

    @Override
    public void send ( String message ) {
        System.out.println( "Email sending ...." + message );
    }
}
