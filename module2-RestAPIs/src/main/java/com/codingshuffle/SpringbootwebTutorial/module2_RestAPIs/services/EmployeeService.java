package com.codingshuffle.SpringbootwebTutorial.module2_RestAPIs.services;

import com.codingshuffle.SpringbootwebTutorial.module2_RestAPIs.dto.EmployeeDTO;
import com.codingshuffle.SpringbootwebTutorial.module2_RestAPIs.entities.EmployeeEntity;
import com.codingshuffle.SpringbootwebTutorial.module2_RestAPIs.repositories.EmployeeRepository;
import org.apache.el.util.ReflectionUtil;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.util.ReflectionUtils;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service                 // this annotation make java class to use as a service ,and it extends component so we create bean of this class and di it to other classes of this project
public class EmployeeService {

    // note -> we need to write the logic of converting the entity to dto logic in service so that controllers only use the dto to connect with service
    // and service use entity to connect to repository -> hence achieve the SpringMVC architecture

    // steps are
    // 1.  add the model mapper maven dependency in pom of project , which is a library used for above transformation of entity to dto in service layer
    // 2. add the model map object in service layer method -> then use its map method
    // 3. map method creates a object of dto based on all the fields in entity class ********** important ....



    // constructor injected the repository and ModelMapper as beans to service layer... so that there instance is created once and used in all the service code !!
    private final EmployeeRepository employeeRepository ;
    private final ModelMapper modelMapper ;

    public EmployeeService(EmployeeRepository employeeRepository, ModelMapper modelMapper) {
        this.employeeRepository = employeeRepository;
        this.modelMapper = modelMapper;
    }



//    // use when employeeDTo is returned by service.......
//   //  how we create a dto object using the entity fields by using the modelMapper so that controller cam use dto only !!!!
//    public EmployeeDTO getEmployeeById(Long id) {
//        EmployeeEntity employeeEntity = employeeRepository.findById(id).orElse(null) ;
////        ModelMapper mapper = new ModelMapper() ;         // mo need to create a new instance in each method -> we DI this as a bean in this service class and make a instance of it once and use in each method in this class ***
//        return modelMapper.map( employeeEntity , EmployeeDTO.class ) ;
//    }


//   the below code is used when ResponseEntity is used to return by employeeService
    public Optional<EmployeeDTO> getEmployeeById(Long id) {

//        Optional<EmployeeEntity> employeeEntity = employeeRepository.findById(id);
//        return employeeEntity.map( employeeEntity1 ->  modelMapper.map( employeeEntity , EmployeeDTO.class ) );

        // simplified manner
        return  employeeRepository.findById(id).map( employeeEntity ->  modelMapper.map( employeeEntity , EmployeeDTO.class ) );

    }





    //most important code to understand [ list is converted to stream than it is mapped to dto and collected back as dto list then returned it ]
    public List<EmployeeDTO> getAllEmployees() {

        List<EmployeeEntity> employeeEntities = employeeRepository.findAll() ;

        return employeeEntities
                .stream()
                .map( employeeEntity -> modelMapper.map(employeeEntity, EmployeeDTO.class) )
                .collect(Collectors.toList());

    }


    // We use ModelMapper twice in this service method (without a service layer, the controller would call employeeRepository.save() directly):
    // 1. Convert the incoming EmployeeDTO into an EmployeeEntity using ModelMapper.
    // 2. Save the EmployeeEntity to the database via employeeRepository.save().
    // 3. Convert the saved EmployeeEntity back into an EmployeeDTO using ModelMapper and return it to the controller.
    public EmployeeDTO createNewEmployee (EmployeeDTO inputEmployee) {

        EmployeeEntity toSaveEntity = modelMapper.map( inputEmployee , EmployeeEntity.class) ;

        EmployeeEntity savedEmployeeEntity = employeeRepository.save( toSaveEntity ) ;

        return modelMapper.map( savedEmployeeEntity , EmployeeDTO.class ) ;

    }



    // We use ModelMapper twice and set the ID explicitly to update an existing record:
    // 1. Convert the incoming EmployeeDTO into an EmployeeEntity using ModelMapper.
    // 2. Set the target employeeId on the entity so JPA updates the existing row instead of creating a new one.
    // 3. Save the updated EmployeeEntity via employeeRepository.save(), convert it back to an EmployeeDTO using modelmapper , and return it.
    public EmployeeDTO updateEmpByID(EmployeeDTO employeeDTO, Long employeeId) {

        EmployeeEntity employeeEntity = modelMapper.map( employeeDTO , EmployeeEntity.class) ;
        employeeEntity.setId( employeeId ) ;
        EmployeeEntity savedEmployeeEntity = employeeRepository.save( employeeEntity);
        return  modelMapper.map( savedEmployeeEntity , EmployeeDTO.class ) ;

    }



    public boolean  isExistsByEmployeeId( Long employeeId ) {
        return  employeeRepository.existsById(employeeId) ;
    }


    // void return type as this method just take employee  with existing id , delete it so not return anything back to dto
    // We check if the record exists first so we don't try to delete a missing ID:
    // 1. Check if an employee with the given employeeId exists in the database.
    // 2. If not found, return false immediately to indicate deletion did not happen.
    // 3. Delete the record via employeeRepository.deleteById() and return true.
    public  boolean deleteEmployeeById(Long employeeId) {

        boolean exists = isExistsByEmployeeId(employeeId) ;
        if( !exists ) return  false ;
        employeeRepository.deleteById( employeeId );
        return true ;
    }





    // We use Reflection to dynamically update only the fields passed in the map:
    // 1. Check if the employee exists; return null if not found.
    // 2. Fetch the existing EmployeeEntity from the database using its ID.
    // 3. Loop through each key-value pair in the updates map, find the matching field on EmployeeEntity, make it accessible, and set its new value.
    // 4. (Next step) Save the updated entity back to the repository and convert it to an EmployeeDTO.
    public EmployeeDTO updatepartialEmpByID(Map< String , Object > updates ,  Long employeeId) {

        boolean exists = isExistsByEmployeeId(employeeId) ;
        if( !exists ) return null ;

        EmployeeEntity employeeEntity = employeeRepository.findById( employeeId).get() ;

        updates.forEach( ( field , value ) -> {
            Field fieldTobeupdated = ReflectionUtils.findField( EmployeeEntity.class , field ) ;
            fieldTobeupdated.setAccessible(true);
            ReflectionUtils.setField( fieldTobeupdated, employeeEntity , value );
        });

        return modelMapper.map( employeeRepository.save( employeeEntity ) , EmployeeDTO.class ) ;
    }
}
