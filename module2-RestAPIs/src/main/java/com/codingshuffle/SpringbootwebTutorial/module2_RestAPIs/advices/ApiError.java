package com.codingshuffle.SpringbootwebTutorial.module2_RestAPIs.advices;

import lombok.Builder;
import lombok.Data;
import org.springframework.http.HttpStatus;

import java.util.List;

//Lombok’s @Builder annotation automatically implements the Builder Design Pattern, allowing you to
// construct complex objects step-by-step with readable, named methods instead of messy constructors.
@Builder
@Data
public class ApiError {

    private HttpStatus status ;
    private  String  message ;

    private List<String > subErrors ;  // eg. validation messages
}
