package com.codingshuffle.SpringbootwebTutorial.module2_RestAPIs.services;

import com.codingshuffle.SpringbootwebTutorial.module2_RestAPIs.dto.EmployeeDTO;
import com.codingshuffle.SpringbootwebTutorial.module2_RestAPIs.entities.EmployeeEntity;
import com.codingshuffle.SpringbootwebTutorial.module2_RestAPIs.exceptions.ResourceNotFoundException;
import com.codingshuffle.SpringbootwebTutorial.module2_RestAPIs.repositories.EmployeeRepository;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.util.ReflectionUtils;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;


/**
 * Service layer: holds the business logic for employees.

 * Data flow in the Spring MVC layers:

 *   Controller  <--- EmployeeDTO --->  Service  <--- EmployeeEntity --->  Repository (database)

 * - The controller only works with DTOs.
 * - The repository only works with entities.
 * - This class sits in the middle and converts between the two using ModelMapper.
 */
// @Service marks this class as a service-layer bean (it is a specialised @Component).
// Spring creates one object of it and injects it wherever it is needed (e.g. into the controller).
@Service
public class EmployeeService {

    // How the Entity -> DTO conversion works (ModelMapper):
    // 1. Add the ModelMapper dependency in pom.xml. It is a library that copies data between objects.
    // 2. Declare a ModelMapper @Bean once in a config class, then inject it here (see the constructor).
    // 3. modelMapper.map(source, Destination.class) creates a new Destination object and
    //    copies every field whose name matches in the source. (Important)


    // Dependencies are injected through the constructor, so Spring creates them once
    // and we reuse the same objects in every method. They are final, so they can never be replaced.
    private final EmployeeRepository employeeRepository;
    private final ModelMapper modelMapper;

    public EmployeeService(EmployeeRepository employeeRepository, ModelMapper modelMapper) {
        this.employeeRepository = employeeRepository;
        this.modelMapper = modelMapper;
    }


    // ------------------------------------------------------------------------------------
    // GET one employee
    // ------------------------------------------------------------------------------------

    // Old version (kept for learning): returned EmployeeDTO directly.
    // Problem: orElse(null) gives null when the id does not exist, and ModelMapper
    // fails when you ask it to map a null source. Optional avoids this.
//    public EmployeeDTO getEmployeeById(Long id) {
//        EmployeeEntity employeeEntity = employeeRepository.findById(id).orElse(null);
//        // No need to create "new ModelMapper()" in every method; we inject one and reuse it.
//        return modelMapper.map(employeeEntity, EmployeeDTO.class);
//    }

    // Returns Optional<EmployeeDTO> because the employee may not exist.
    // An empty Optional means "not found"; the caller (controller) decides what to do with it.
    //
    // WHY there is NO exists-check here:
    // findById() already tells us whether the employee exists (empty Optional = not found).
    // Calling existsById() first would only run a second, useless database query.
    public Optional<EmployeeDTO> getEmployeeById(Long id) {

        // Step-by-step version (kept for learning).
        // BUG in this version: inside the lambda it maps "employeeEntity" (the Optional itself)
        // instead of the lambda parameter "employeeEntity1" (the actual entity).
//        Optional<EmployeeEntity> employeeEntity = employeeRepository.findById(id);
//        return employeeEntity.map(employeeEntity1 -> modelMapper.map(employeeEntity, EmployeeDTO.class));

        // Short version: if an entity is found, convert it to EmployeeDTO; otherwise stay empty.
        return employeeRepository.findById(id)
                .map(employeeEntity -> modelMapper.map(employeeEntity, EmployeeDTO.class));
    }


    // ------------------------------------------------------------------------------------
    // GET all employees
    // ------------------------------------------------------------------------------------

    // Most important pattern to understand here:
    // list of entities -> stream -> map each entity to a DTO -> collect back into a list of DTOs.
    public List<EmployeeDTO> getAllEmployees() {

        List<EmployeeEntity> employeeEntities = employeeRepository.findAll();

        return employeeEntities
                .stream()
                .map(employeeEntity -> modelMapper.map(employeeEntity, EmployeeDTO.class))
                .collect(Collectors.toList());
    }


    // ------------------------------------------------------------------------------------
    // CREATE employee
    // ------------------------------------------------------------------------------------

    // ModelMapper is used twice, because the controller must never see the entity:
    // 1. Convert the incoming EmployeeDTO into an EmployeeEntity.
    // 2. Save the entity to the database with employeeRepository.save().
    // 3. Convert the saved entity back into an EmployeeDTO and return it to the controller.
    //
    // WHY there is NO exists-check here:
    // We are creating a NEW record. The database generates its id, so there is no
    // existing employee that could be "not found".
    //
    // We map the SAVED entity (not the input), because it already contains the generated id.
    public EmployeeDTO createNewEmployee(EmployeeDTO inputEmployee) {

        EmployeeEntity toSaveEntity = modelMapper.map(inputEmployee, EmployeeEntity.class);

        EmployeeEntity savedEmployeeEntity = employeeRepository.save(toSaveEntity);

        return modelMapper.map(savedEmployeeEntity, EmployeeDTO.class);
    }


    // ------------------------------------------------------------------------------------
    // UPDATE employee completely (PUT)
    // ------------------------------------------------------------------------------------

    // Replaces the whole employee with the data from the DTO:
    // 1. Check that the employee with this id exists (throws ResourceNotFoundException if not).
    // 2. Convert the incoming EmployeeDTO into an EmployeeEntity.
    // 3. Set the id from the URL on the entity, so JPA updates the existing row.
    // 4. Save it and return the saved entity converted back to an EmployeeDTO.
    //
    // WHY the exists-check is needed here:
    // save() works as "insert or update". If the id does not exist in the database,
    // save() would silently INSERT a brand new employee instead of updating one,
    // and the client would wrongly think the update worked.
    //
    // We use existsById() (not findById()) because a PUT replaces all fields anyway,
    // so we do not need the old data, only to know that the row exists.
    public EmployeeDTO updateEmpByID(EmployeeDTO employeeDTO, Long employeeId) {

        throwIfEmployeeNotFound(employeeId);

        EmployeeEntity employeeEntity = modelMapper.map(employeeDTO, EmployeeEntity.class);
        employeeEntity.setId(employeeId);

        EmployeeEntity savedEmployeeEntity = employeeRepository.save(employeeEntity);

        return modelMapper.map(savedEmployeeEntity, EmployeeDTO.class);
    }


    // ------------------------------------------------------------------------------------
    // Reusable "does this employee exist?" check
    // ------------------------------------------------------------------------------------

    // Throws ResourceNotFoundException if no employee has this id.
    // GlobalExceptionHandler then turns that exception into a 404 response.
    //
    // Without this helper, every method would repeat the same 2 lines:
    //     if (!employeeRepository.existsById(id)) throw new ResourceNotFoundException(...);
    // Keeping it in one place makes the code shorter, cleaner and easy to change later.
    //
    // It is private because it is only a helper for this class.
    // Its old name "isExistsByEmployeeId" suggested it returns a boolean, but it returns nothing
    // and throws instead, so it is renamed to say what it really does.
    private void throwIfEmployeeNotFound(Long employeeId) {
        boolean exists = employeeRepository.existsById(employeeId);
        if (!exists) throw new ResourceNotFoundException("Employee not found with id " + employeeId);
    }


    // ------------------------------------------------------------------------------------
    // DELETE employee
    // ------------------------------------------------------------------------------------

    // Deletes the employee with the given id:
    // 1. Check that the employee exists (throws ResourceNotFoundException if not).
    // 2. Delete the record with employeeRepository.deleteById().
    // 3. Return true.
    //
    // WHY the exists-check is needed here:
    // In recent Spring Data versions (Spring Boot 3+), deleteById() does nothing when the id
    // does not exist. The client would get a "success" response for deleting something
    // that was never there. (Older versions threw EmptyResultDataAccessException instead.)
    //
    // Note: this method can only return true. If the employee is missing, an exception is
    // thrown before we reach the return line. The boolean is kept only so the controller
    // keeps working; it could be changed to void later.
    public boolean deleteEmployeeById(Long employeeId) {

        throwIfEmployeeNotFound(employeeId);

        employeeRepository.deleteById(employeeId);
        return true;
    }


    // ------------------------------------------------------------------------------------
    // UPDATE employee partially (PATCH)
    // ------------------------------------------------------------------------------------

    // Updates only the fields sent by the client, using Reflection:
    // 1. Fetch the existing employee (throws ResourceNotFoundException if not found).
    // 2. Loop through every key-value pair in the "updates" map (key = field name, value = new value).
    // 3. For each pair, find that field in EmployeeEntity, make it accessible and set the new value.
    // 4. Save the entity and return it converted to an EmployeeDTO.
    //
    // WHY we use findById().orElseThrow() here and not throwIfEmployeeNotFound():
    // For PATCH we need the existing data (to change only some fields), so we must load the
    // entity anyway. orElseThrow() does the "exists" check and the loading in ONE query.
    // The old way (existsById + findById().get()) used two queries, and .get() could throw
    // a confusing NoSuchElementException.
    public EmployeeDTO updatepartialEmpByID(Map<String, Object> updates, Long employeeId) {

        EmployeeEntity employeeEntity = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id " + employeeId));

        updates.forEach((fieldName, newValue) -> {

            Field fieldToBeUpdated = ReflectionUtils.findField(EmployeeEntity.class, fieldName);

            // findField() returns null when the entity has no field with this name.
            // Without this check we would get a confusing NullPointerException on the next line.
            if (fieldToBeUpdated == null) {
                throw new IllegalArgumentException("Invalid field in update request: " + fieldName);
            }

            fieldToBeUpdated.setAccessible(true);   // entity fields are private, so we must unlock them first
            ReflectionUtils.setField(fieldToBeUpdated, employeeEntity, newValue);
        });

        EmployeeEntity savedEmployeeEntity = employeeRepository.save(employeeEntity);
        return modelMapper.map(savedEmployeeEntity, EmployeeDTO.class);
    }
}