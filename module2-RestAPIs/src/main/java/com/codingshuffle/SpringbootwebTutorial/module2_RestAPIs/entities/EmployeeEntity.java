package com.codingshuffle.SpringbootwebTutorial.module2_RestAPIs.entities;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Entity             // tells the hibernate which java class is converted to table in db
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table( name = "employees")      // if not defined java class name is used as table name created on db
public class EmployeeEntity {

    @Id                     // used to define the primary key in table
//    @GeneratedValue( strategy = GenerationType.AUTO )      // this makes id allocation not sequential as batch pre-allocation is done [ see notes for more info ]
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private  String name ;

    private  String email ;

    private  Integer age ;

    private LocalDate dateofJoining ;

    @JsonProperty("isActive")
    private Boolean isActive  ;

    // new fields are added to entity and dto to learn the annotated validation in detail !!
    private String role ;   // ADMIN / USER

    private Integer salary ;



    // note - > hibernate is not return the data of these fields in response when repository's instance is used in return type of controller's request methods
    // reason is we do not defined getters and setters for these private fields so hibernate have problem to access
    // to prevent this we add a library
    // called as LOMBOK maven dependency so we got annotations to add in entity class that allows to hibernate to access those private fields

}
