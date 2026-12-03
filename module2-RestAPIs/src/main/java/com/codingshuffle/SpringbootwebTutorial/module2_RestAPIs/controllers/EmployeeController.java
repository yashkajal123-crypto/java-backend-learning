package com.codingshuffle.SpringbootwebTutorial.module2_RestAPIs.controllers;

import com.codingshuffle.SpringbootwebTutorial.module2_RestAPIs.dto.EmployeeDTO;
import com.codingshuffle.SpringbootwebTutorial.module2_RestAPIs.entities.EmployeeEntity;
import com.codingshuffle.SpringbootwebTutorial.module2_RestAPIs.repositories.EmployeeRepository;

import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping(path = "/employees")
public class EmployeeController {


    // Constructor type DI here
    // bad practice -> just for demo here how to connect repo to controll and use it to return as a response to request methods !!
    private final EmployeeRepository employeeRepository ;

    public EmployeeController( EmployeeRepository employeeRepository ) {
        this.employeeRepository = employeeRepository ;
    }



    // optional dto is created in below method and returned as  it is efficient to deal with null objects
    // how , as if dto returns null it is wrapped as optional first and then returned !!!
        @GetMapping( "/{employeeId}")
        public EmployeeEntity getEmployeebyID(@PathVariable( name = "employeeId" ) Long Id ) {  // path variable annotation is used when parameter passed is mandatory in url to specify the resource
            return employeeRepository.findById(Id).orElse( null);
        }



    // another illustration here.......
        @GetMapping
        public List<EmployeeEntity> getAllEmployees( @RequestParam( required = false , name = "inputAge") Integer age ,
                                      @RequestParam( required = false ) String sortBy ) {
            return employeeRepository.findAll() ;
        }




    // use case of @requestbody to get java object using the json / xml data is send by client ............
        @PostMapping
        public EmployeeEntity createNewEmployee(@RequestBody EmployeeEntity inputEmployee){
            return employeeRepository.save(inputEmployee) ;
        }


        @PutMapping
        public String updateEmpByID() {
            return "Hello from PUT" ;
        }

}
