package com.codingshuffle.SpringbootwebTutorial.module2_RestAPIs.controllers;

import com.codingshuffle.SpringbootwebTutorial.module2_RestAPIs.dto.EmployeeDTO;
import jakarta.annotation.PostConstruct;
import jakarta.persistence.criteria.CriteriaBuilder;
import org.springframework.web.bind.annotation.*;

import java.io.InputStream;
import java.time.LocalDate;

@RestController
// adding the parent requestmapping path then not need to mention that on every method path
@RequestMapping(path = "/employees")
public class EmployeeController {


//    // demo
//    @GetMapping( path = "/getmysecretmessage")
//    public String getmysecretmessage(){
//        return "Secret message - 34567890@#4567 " ;
//    }


//    // response is shown as JSON format -> done by Jackson library when java object is passed through the http message converter .......
//    @GetMapping( "/{employeeId}")
//    public EmployeeDTO getEmployeebyID( @PathVariable Long employeeId ) {  // path variable annotation is used when parameter passed is mandatory in url to specify the resource
//        return new EmployeeDTO( employeeId ,  "Yash" , "Yashkajal123@gmail.com" , 24 , LocalDate.of( 2026 , 9 , 14) , true)  ;
//    }


    // usecase when name of paramter in url and code is different ....
    @GetMapping( "/{employeeId}")
    public EmployeeDTO getEmployeebyID( @PathVariable( name = "employeeId" ) Long Id ) {  // path variable annotation is used when parameter passed is mandatory in url to specify the resource
        return new EmployeeDTO( Id ,  "Yash" , "Yashkajal123@gmail.com" , 24 , LocalDate.of( 2026 , 9 , 14) , true)  ;
    }



//    // illustration of using request param when parameter is optional not mandatory to access resource using url path
//    // no need to below path specifying  when parent mapping  is defined on controller class
//    @GetMapping( path = "/employees")
//    public String getAllEmployees(@RequestParam Integer age ) {
//        return " hi age" + age;
//    }



    // another illustration here.......
    @GetMapping
    public String getAllEmployees(@RequestParam( required = false ) Integer age ,
                                  @RequestParam( required = false ) String sortBy ) {
        return " hi age" + age + " " +  sortBy ;
    }


    // note above get requests are handled by the browser efficiently
    // but for other http requests need html page or frontend on browser to view
    // so , we need Request client like POSTMAN for other requests ..........


//    // demo post
//    @PostMapping
//    public String createNewEmployee(){
//        return "Hello from POST" ;
//    }



// use case of @requestbody to get java object using the json / xml data is send by client ............
    @PostMapping
    public EmployeeDTO createNewEmployee(@RequestBody EmployeeDTO inputEmployee){
        inputEmployee.setId(100L);
        return inputEmployee ;
    }


    @PutMapping
    public String updateEmpByID() {
        return "Hello from PUT" ;
    }

}
