package com.codingshuffle.SpringbootwebTutorial.module2_RestAPIs.advices;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

@Data        // to make getters and setters for this class using lombok annotations
public class ApiResponse<T>{  // wrapper class is defined here

    @JsonFormat( pattern = "HH:mm:ss dd-MM-yyyy" )         // now convert the default format of timestamp to Json one -> then check for the pattern as needed ***
    private LocalDateTime timestamp ;

    private T data ;  // filled on success

    private ApiError error ;  // filled  on  error

    // default constructor is defined here so the timestamp is set at one place
    public ApiResponse() {
        this.timestamp = LocalDateTime.now() ;
    }


    public ApiResponse(T data) {
        this() ;                               // called the default constructor here
        this.data = data;
    }

    public ApiResponse(ApiError error) {
        this() ;
        this.error = error;
    }


}
