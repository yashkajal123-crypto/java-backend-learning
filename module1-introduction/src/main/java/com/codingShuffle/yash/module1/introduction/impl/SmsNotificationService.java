package com.codingShuffle.yash.module1.introduction.impl;

import com.codingShuffle.yash.module1.introduction.NotificationService;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;


@Component
@Qualifier("Smsnotif")
//@ConditionalOnProperty( name = "notification.type" , havingValue = "sms")
public class SmsNotificationService implements NotificationService {

    @Override
    public void send ( String message ) {
        System.out.println( "Sms sending ...." + message );
    }

}

