package com.codingShuffle.JpaTutorial.module3_jpaTuts.repositories;


import com.codingShuffle.JpaTutorial.module3_jpaTuts.entities.ProductEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

// THIS ANNOTATION IS OPTIONAL ON JAVA INTERFACES , spring data detects the java interfaces automatically
@Repository         // it extends @component so we can create a bean of this repository class
public interface ProductRepository extends JpaRepository<ProductEntity , Long > {

    /*
     * Custom Derived Query Methods:
     * Spring Data JPA automatically generates the underlying SQL/JPQL queries at runtime
     * by parsing the method names below.
     * Rule: Method names must strictly follow camelCase and match exact field names in ProductEntity.
     */


    // Finds all products matching the given title (e.g., WHERE title = ?)
    List<ProductEntity> findByTitle(String pepsi);



    // Finds all products created after a specific timestamp (e.g., WHERE created_at > ?)
    List<ProductEntity> findByCreatedAtAfter(LocalDateTime after );




    // Combines multiple entity fields using 'And' (e.g., WHERE quantity = ? AND price = ?)
    // Fixed return type: changed from ProductRepository to ProductEntity
    List<ProductEntity> findByQuantityAndPrice(int quantity , BigDecimal price );




    List<ProductEntity> findByQuantityGreaterThanAndPriceLessThan(int quantity , BigDecimal price );



    List<ProductEntity> findByTitleLike(String title );



    List<ProductEntity> findByTitleIgnoreCase(String title );


//    // these fields of entity  are used to create the custom query method -> as their combined pair is unique defined in table ->
//    // hence returns single value in query derivation ( important )
//    // WE USE OPTIONAL WRAPPER CLASS so that nullPointerException is handled at startup by filling it correctly as null is not handled by hibernate
//    Optional<ProductEntity> findByTitleAndPrice(String title , BigDecimal price ) ;





    // above query method's implementation using the @query(JPQL) for more complex queries ->
    // TWO JPQL SYNTAX implementation in query annotation is shown below **********
        //    @Query( "select e from ProductEntity e where  e.title=?1 and e.price=?2")
        @Query( "select e from ProductEntity e where  e.title=:title and e.price=:price")
        Optional<ProductEntity> findByTitleAndPrice(String title , BigDecimal price ) ;








}
