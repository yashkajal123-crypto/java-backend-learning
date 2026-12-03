package com.codingshuffle.SpringbootwebTutorial.module2_RestAPIs.controllers;

import com.codingshuffle.SpringbootwebTutorial.module2_RestAPIs.dto.EmployeeDTO;
import com.codingshuffle.SpringbootwebTutorial.module2_RestAPIs.entities.EmployeeEntity;

import com.codingshuffle.SpringbootwebTutorial.module2_RestAPIs.services.EmployeeService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping(path = "/employees")
public class EmployeeController {


    // notes are -> using the service layer instance we completely remove repository from controller ( direct access which is bad practice
    // now as we know -> DTO are used in controller to access data between the controller and service layer only , so we need to transform entity here to Dto
    // after done that replace the EmployeeEntity to EmployeeDTO as return type of all methods in controller class .


    // constructor injected this service to controller ......
    private final EmployeeService employeeService ;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }



    // employeeService's getEmployeeByID method will return the dto as we're using the model mapper there in service layer logic !!! important transformation here
        @GetMapping( "/{employeeId}")
        public EmployeeDTO getEmployeeID(@PathVariable( name = "employeeId" ) Long Id ) {
            return employeeService.getEmployeeById(Id) ;
        }



        // here getALLEmployee method  will return a list of EmployeeDTO ( due to transformation logic applied there )
        @GetMapping
        public List<EmployeeDTO> getAllEmployees( @RequestParam( required = false , name = "inputAge") Integer age ,
                                                                    @RequestParam( required = false ) String sortBy ) {
            return employeeService.getAllEmployees() ;
        }


        // here createNewEmployee method of service class returns the saved dto
        @PostMapping
        public EmployeeDTO createNewEmployee( @Valid  @RequestBody EmployeeDTO inputEmployee){
            return employeeService.createNewEmployee(inputEmployee) ;
        }



        @PutMapping
        public String updateEmpByID() {
            return "Hello from PUT" ;
        }

}
