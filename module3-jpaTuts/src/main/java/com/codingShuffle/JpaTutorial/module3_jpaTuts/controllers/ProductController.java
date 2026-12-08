package com.codingShuffle.JpaTutorial.module3_jpaTuts.controllers;


// Page, Pageable and Sort are used by the earlier (commented-out) steps below.
import com.codingShuffle.JpaTutorial.module3_jpaTuts.entities.ProductEntity;
import com.codingShuffle.JpaTutorial.module3_jpaTuts.repositories.ProductRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Learning controller for SORTING and PAGINATION with Spring Data JPA.
 *
 * Endpoint : GET /products?title=<text>&sortBy=<field>&pageNumber=<n>
 * Example  : GET /products?title=choco&sortBy=price&pageNumber=1
 *
 * The steps inside this class are kept from the simplest to the final version:
 *   1. sorting with a query method name   (sort is hard-coded)
 *   2. sorting with the Sort parameter    (sort is dynamic)
 *   3. sorting with the Sort class        (several fields / directions)
 *   4. pagination with findAll(Pageable)  (predefined method)
 *   5. pagination + title filter + sort   (derived query method)  <-- ACTIVE CODE
 */
@RestController
@RequestMapping(path = "/products")
public class ProductController {


    // Number of records returned per page.
    private static final int PAGE_SIZE = 5;



    // The repository is injected directly into the controller on purpose: the goal here is
    // to learn paging and sorting, not a production-ready layered (controller -> service
    // -> repository) architecture.
    private final ProductRepository productRepository;

    // Constructor injection: Spring passes the ProductRepository bean automatically.
    public ProductController(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }




    // STEP 1 - Sorting using a query method name.
    // "Tightly coupled": the sort field (price) is written inside the repository method
    // name, so the client can never choose a different sort.
//    // tightly coupled with sorting parameter ->  sorting using query methods !!
//    @GetMapping
//    public List<ProductEntity> getAllProducts(){
//        return  productRepository.findByOrderByPrice() ;
//    }



    // STEP 2 - Sorting using the Sort parameter (the most preferred way).
    // The sort field comes from the request (?sortBy=price), so one repository method
    // supports every sort. Sort.Direction.DESC applies to BOTH fields: sortBy first,
    // then price as the tie-breaker.
//    // Fetches all products and applies dynamic sorting (avoids tight coupling) -> using the sort parameter way of sorting { most preferred manner of sorting }
//    @GetMapping
//    public List<ProductEntity> getAllProducts(@RequestParam(defaultValue = "id") String sortBy){
//        return  productRepository.findBy( Sort.by( Sort.Direction.DESC , sortBy, "price"  )) ;
//    }




    // STEP 3 - Sorting using Sort.Order for a separate direction on each field.
    // Here: sortBy descending, then title descending (use Order.asc(...) for ascending).
//    // sorting using the Sort class !!
//    @GetMapping
//    public List<ProductEntity> getAllProducts(@RequestParam(defaultValue = "id") String sortBy) {
//        return productRepository.findBy(Sort.by(
//                Sort.Order.desc(sortBy),
//                Sort.Order.desc("title")
//        ));
//    }





    // STEP 4 - Pagination with the predefined findAll(Pageable).
    // Pageable = page number + page size + sort. findAll(pageable) returns a Page<ProductEntity>
    // (rows + totals); getContent() extracts just the List of rows.
//    // we do pagination here, and we use the predefined method findAll() instead of custom query methods as in above till now !!
//    @GetMapping
//    public List<ProductEntity> getAllProducts(
//            @RequestParam(defaultValue = "id") String sortBy,
//            @RequestParam(defaultValue = "0") Integer pageNumber) {             // note that -> by default page starts its index from 0 not 1 ***
//        // Creating an instance of Pageable with sorting applied
//        Pageable  pageable = PageRequest.of(
//                pageNumber,
//                PAGE_SIZE,
//                Sort.by(sortBy));
//
    ////        return productRepository.findAll(pageable) ;         // we implement pagination using the pageable interface defined in Spring Data JPA !!
//        return productRepository.findAll(pageable).getContent() ;      // when return this content -> change the return type of method from page to list *****
//    }




    // STEP 5 (FINAL) - Pagination + search by title + sorting, in one derived query method.
    //
    // Request parameters (all optional):
    //   title      -> text to search inside the product title, ignoring case ("" matches all)
    //   sortBy     -> entity FIELD name to sort by, ascending (default: id)
    //   pageNumber -> page index, starts at 0 (default: 0)
    //
    // Flow: PageRequest.of(page, size, sort) builds the Pageable -> Spring Data adds
    // WHERE (title contains text), ORDER BY (sortBy) and LIMIT/OFFSET -> returns one page of rows.
    //
    // Note: any derived query method can take a Pageable as its LAST argument; the Pageable
    // argument is what enables paging, not the method name. Because the return type is List,
    // no total count is available (use Page<ProductEntity> if totalPages is needed).
    // Warning: an unknown sortBy value throws an exception (HTTP 500).
    @GetMapping
    public List<ProductEntity> getAllProducts(
            @RequestParam(defaultValue = "") String title ,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "0") Integer pageNumber) {

        return productRepository.findByTitleContainingIgnoreCase(
                title,
                PageRequest.of(
                        pageNumber,
                        PAGE_SIZE,
                        Sort.by(sortBy)
                )
        ) ;

    }


}