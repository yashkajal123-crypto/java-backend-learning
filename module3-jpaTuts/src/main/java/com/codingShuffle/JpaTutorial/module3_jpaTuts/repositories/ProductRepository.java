package com.codingShuffle.JpaTutorial.module3_jpaTuts.repositories;


import com.codingShuffle.JpaTutorial.module3_jpaTuts.entities.ProductEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Data-access layer for ProductEntity.
 *
 * JpaRepository<ProductEntity, Long> -> ProductEntity is the entity type and Long is the type
 * of its @Id field. It gives ready-made methods: save, findById, findAll, findAll(Sort),
 * findAll(Pageable), deleteById, count ...
 *
 * Custom methods below are DERIVED QUERIES: Spring Data reads the method name at startup,
 * builds the query, and Hibernate turns it into SQL. Method names must use the entity FIELD
 * names (title, not the column name title_x). A wrong name stops the application at startup.
 */
// @Repository is optional on interfaces: Spring Data detects interfaces that extend
// JpaRepository automatically. It is kept here to mark the layer (it is a @Component).
@Repository
public interface ProductRepository extends JpaRepository<ProductEntity , Long > {

    // ===================================== 1. SORTING =====================================

    // (a) Sort written inside the method name: ORDER BY price ASC.
    // "findBy" with no condition = no WHERE clause = all rows.
    // Limitation: the order is fixed at compile time, so every different sort needs a
    // new method (findByOrderByPriceDesc, findByOrderByTitle ...).
//    // tightly coupled sorting parameter[ price here ]  =>  sorting using query methods  !!
//    List<ProductEntity> findByOrderByPrice();


    // (b) Sort passed as a parameter: the caller decides the field(s) and direction.
    // No condition after "By" means all rows; the Sort argument adds ORDER BY at runtime.
    // Same result as the built-in findAll(Sort). Use this form to add conditions later,
    // e.g. findByTitle(String title, Sort sort).
    List<ProductEntity> findBy(Sort sort);



    // ================================ 2. DERIVED QUERY METHODS ================================

    // Finds all products matching the given title (e.g., WHERE title = ?)
    // The parameter name does not matter; the order of parameters does.
    List<ProductEntity> findByTitle(String pepsi);



    // Finds all products created after a specific timestamp (e.g., WHERE created_at > ?)
    List<ProductEntity> findByCreatedAtAfter(LocalDateTime after );




    // Combines multiple entity fields using 'And' (e.g., WHERE quantity = ? AND price = ?)
    // Fixed return type: changed from ProductRepository to ProductEntity
    List<ProductEntity> findByQuantityAndPrice(int quantity , BigDecimal price );



    // WHERE quantity > ? AND price < ?
    List<ProductEntity> findByQuantityGreaterThanAndPriceLessThan(int quantity , BigDecimal price );


    // WHERE title LIKE ?  ->  the caller must supply the % wildcards, e.g. "%Choco%"
    List<ProductEntity> findByTitleLike(String title );



    // we need this method name with single parameter to perform test defined in test class !!!
    // WHERE UPPER(title) = UPPER(?)  ->  an equality check ignoring case, NOT a pattern
    // search, so "%" is treated as a normal character here.
    List<ProductEntity> findByTitleIgnoreCase(String title);



    // ================================ 3. PAGINATION + FILTER ================================

    // the below method name is crucial -> as per custom query methods rules to perform pagination and filtering as need here [ complex task ]
    // this query method is used to implement pagination + filter search by title after page created  + return list directly in controller method even pass pageable here !!
    //
    // Containing  -> adds the % wildcards for you (title contains the text)
    // IgnoreCase  -> upper/lower case does not matter
    // Pageable    -> must be the LAST parameter; carries page number, page size and sort, and
    //                adds LIMIT/OFFSET + ORDER BY to the query
    // List return -> only the rows of the requested page (no total count query).
    //                Return Page<ProductEntity> to also get totalElements and totalPages,
    //                or Slice<ProductEntity> to only know whether a next page exists.
    List<ProductEntity> findByTitleContainingIgnoreCase(String title , Pageable pageable);





    // ============================ 4. SINGLE RESULT: DERIVED vs @Query ============================

//    // these fields of entity  are used to create the custom query method -> as their combined pair is unique defined in table ->
//    // hence returns single value in query derivation ( important )
//    // WE USE OPTIONAL WRAPPER CLASS so that nullPointerException is handled at startup by filling it correctly as null is not handled by hibernate
//    Optional<ProductEntity> findByTitleAndPrice(String title , BigDecimal price ) ;



    // above query method's implementation using the @query(JPQL) for more complex queries ->
    // TWO JPQL SYNTAX implementation in query annotation is shown below **********
    //
    // JPQL uses the ENTITY name (ProductEntity) and FIELD names (title, price), not the
    // table (Product_Table) or column (title_x) names.
    //   positional parameters : ?1, ?2   (by position, commented-out version below)
    //   named parameters      : :title, :price   (by name, active version below)
    // Named parameters are matched to the Java parameter names (this works because Spring
    // Boot compiles with -parameters); adding @Param("title") makes it explicit and safe.
    // Optional<ProductEntity>: empty when no row matches. The (title, price) pair is unique
    // in the table, so at most one row can match.
    //    @Query( "select e from ProductEntity e where  e.title=?1 and e.price=?2")
    @Query( "select e from ProductEntity e where  e.title=:title and e.price=:price")
    Optional<ProductEntity> findByTitleAndPrice(String title , BigDecimal price ) ;



}