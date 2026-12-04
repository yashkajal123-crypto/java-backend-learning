package com.codingshuffle.SpringbootwebTutorial.module2_RestAPIs.controllers;
import com.codingshuffle.SpringbootwebTutorial.module2_RestAPIs.dto.EmployeeDTO;
import com.codingshuffle.SpringbootwebTutorial.module2_RestAPIs.services.EmployeeService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;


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



    // change all the EmployeeDTO as a return type to responseEntity return type so that it can be used to create more meaningful return types and response status codes for request mappings
    // for example -> for post requests -> dto return type gives 200 status code , whereas ResponseEntity gives 201 status code which is more accurate and better for production grade api building



    // employeeService's getEmployeeByID method will return the dto as we're using the model mapper there in service layer logic !!! important transformation here
        @GetMapping( "/{employeeId}")
        public ResponseEntity<EmployeeDTO> getEmployeeID(@PathVariable( name = "employeeId" ) Long Id ) {

            // simple way
            // return employeeService.getEmployeeById(Id) ;

            // using the ResponseEntity<> wrapper class method way....
            Optional<EmployeeDTO> employeeDTO = employeeService.getEmployeeById(Id) ;
            return employeeDTO
                    .map( employeeDTO1 -> ResponseEntity.ok(employeeDTO1))
                    .orElse(ResponseEntity.notFound().build() ) ;

     }



        // here getALLEmployee method  will return a list of EmployeeDTO ( due to transformation logic applied there )
        @GetMapping
        public ResponseEntity<List<EmployeeDTO>> getAllEmployees( @RequestParam( required = false , name = "inputAge") Integer age ,
                                                                    @RequestParam( required = false ) String sortBy ) {
            return ResponseEntity.ok(employeeService.getAllEmployees()) ;
        }




        // here createNewEmployee method of service class returns the saved dto
        @PostMapping
        public  ResponseEntity< EmployeeDTO >  createNewEmployee( @RequestBody EmployeeDTO inputEmployee){

            EmployeeDTO savedEmployee = employeeService.createNewEmployee(inputEmployee) ;
            return new ResponseEntity<>( savedEmployee  , HttpStatus.CREATED) ;

        }



        @PutMapping(path = "/{employeeId}")
        public  ResponseEntity< EmployeeDTO >   updateEmpByID( @RequestBody EmployeeDTO employeeDTO , @PathVariable Long employeeId ) {
            return ResponseEntity.ok(employeeService.updateEmpByID( employeeDTO , employeeId));
        }




        @DeleteMapping("/{employeeId}")
        public ResponseEntity<Boolean> deleteEmployeeById( @PathVariable Long employeeId) {
            boolean gotDeleted = employeeService.deleteEmployeeById(employeeId );
            if(gotDeleted) return ResponseEntity.ok(true) ;
            else return ResponseEntity.notFound().build() ;
        }





        // we do not pass the whole dto object here -> as we need change in only some fields of a object -> use map < key , value >  to change some fields only
        @PatchMapping(path =  "/{employeeId}")
        public ResponseEntity< EmployeeDTO >  updatePartialEmpByID(@RequestBody Map< String , Object > updates
                , @PathVariable Long employeeId ) {

            EmployeeDTO employeeDTO = employeeService.updatepartialEmpByID( updates , employeeId);
            if(employeeDTO == null ) return ResponseEntity.notFound().build() ;
            else return ResponseEntity.ok(employeeDTO);
        }


}
