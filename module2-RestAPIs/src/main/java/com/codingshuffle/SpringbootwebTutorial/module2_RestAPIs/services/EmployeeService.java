package com.codingshuffle.SpringbootwebTutorial.module2_RestAPIs.services;

import com.codingshuffle.SpringbootwebTutorial.module2_RestAPIs.dto.EmployeeDTO;
import com.codingshuffle.SpringbootwebTutorial.module2_RestAPIs.entities.EmployeeEntity;
import com.codingshuffle.SpringbootwebTutorial.module2_RestAPIs.repositories.EmployeeRepository;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.List;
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




// how we create a dto object using the entity fields by using the modelmapper so that controller cam use dto only !!!!
    public EmployeeDTO getEmployeeById(Long id) {

        EmployeeEntity employeeEntity = employeeRepository.findById(id).orElse(null) ;

//        ModelMapper mapper = new ModelMapper() ;         // mo need to create a new instance in each method -> we DI this as a bean in this service class and make a instance of it once and use in each method in this class ***

        return modelMapper.map( employeeEntity , EmployeeDTO.class ) ;

    }


//most important code to understand [ list is converted to stream than it is mapped to dto and collected back as dto list then returned it ]
    public List<EmployeeDTO> getAllEmployees() {

        List<EmployeeEntity> employeeEntities = employeeRepository.findAll() ;

        return employeeEntities
                .stream()
                .map( employeeEntity -> modelMapper.map(employeeEntities, EmployeeDTO.class) )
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
}
