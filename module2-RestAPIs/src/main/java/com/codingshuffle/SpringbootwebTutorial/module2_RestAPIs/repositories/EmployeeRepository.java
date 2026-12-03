package com.codingshuffle.SpringbootwebTutorial.module2_RestAPIs.repositories;

import com.codingshuffle.SpringbootwebTutorial.module2_RestAPIs.entities.EmployeeEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

// below annotation is extended from @component so it created as a bean and can be injected to other classes in project
@Repository           // this annotation make this java class to perform operations needed in table created using entity class // we define interface that extends jpa here -> nowadays practice that makes everything automatic like magic
public interface EmployeeRepository extends JpaRepository<EmployeeEntity , Long > {
    Long id(Long id);

    // connect this to controller using constructor di , directly that is actually a bad practice
}
