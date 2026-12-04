package com.codingshuffle.SpringbootwebTutorial.module2_RestAPIs.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;


// we replace the manual getter and setter to lombok library getter and setter to make Json naming consistent ( important )
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeDTO {

      private Long id ;

      private  String name ;

    private  String email ;

     private  Integer age ;

    private LocalDate dateofJoining ;


    // this annotation explicitly maps a Java field to a specific JSON key name during serialization (Java to JSON) and deserialization (JSON to Java).
    // It is used in DTOs whenever your Java variable name does not match the JSON key name expected by the client or external API.
     @JsonProperty("isActive")
     private Boolean isActive ;


}
