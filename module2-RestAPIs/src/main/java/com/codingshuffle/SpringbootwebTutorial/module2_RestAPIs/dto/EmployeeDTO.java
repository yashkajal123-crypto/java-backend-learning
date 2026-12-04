package com.codingshuffle.SpringbootwebTutorial.module2_RestAPIs.dto;

import com.codingshuffle.SpringbootwebTutorial.module2_RestAPIs.annotations.EmployeeRoleValidation;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.*;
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

    // the below annotations comes from validation library added as dependency -> used to input check from user / employees at requests methods  in controller code
    // while some are costumed created as per need in project


    private Long id ;

    @NotBlank( message =  "employee name should not be empty ")
    @Size( min = 3 , max = 10 , message = "no. of characters in name should be in range of [3,10] ")
    private  String name ;



    @NotBlank( message =  "employee email  should not be empty ")
    @Email(message = "email should be a valid email format ")
    private  String email ;


    // for age notBlank is not used but notnull is used *******
    @NotNull( message =  "employee age  should not be empty ")
    @Max( value =80 , message = "age of Employee cannot be greater than 80")
    @Min( value = 18, message = "age of Employee cannot be less than 80")
    private  Integer age ;




    @NotBlank( message =  "employee Role should not be empty ")
//    @Pattern( regexp = "^(ADMIN|USER)$" , message = "role of Employee can be of ADMIN or a USER" )     // we cannot use this standard annotation and create a custom one
    @EmployeeRoleValidation                 // custom created validation annotation
    private String role ;                 // ADMIN,USER




    // means for integer fields NOT BLANK  is not used instead we use the NOTNULL annotation always !!
    @NotNull( message =  "employee's salary  should not be empty ")
    @Positive( message = "salary of the Employee must be positive ")
    @Digits( integer = 6 , fraction = 2 , message = "the salary can be in the form of XXXXX.YY")
    @DecimalMax(value = "100000.99")     // prints default message if not specified that is -> must be less than or equal to max value given
    @DecimalMin( value = "100.99" , message = " must be greater than or equal to ")
    private Double salary ;



    @PastOrPresent( message = " Employee's dateOfJoining should not be in future in anyways ")
    private LocalDate dateofJoining ;



    @AssertTrue( message = " Employee should be active ")
     @JsonProperty("isActive")
     private Boolean isActive ;


}
