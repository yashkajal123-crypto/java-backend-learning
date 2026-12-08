package com.codingShuffle.JpaTutorial.module3_jpaTuts;

import com.codingShuffle.JpaTutorial.module3_jpaTuts.entities.ProductEntity;
import com.codingShuffle.JpaTutorial.module3_jpaTuts.repositories.ProductRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@SpringBootTest
class Module3JpaTutsApplicationTests {


	@Autowired
	ProductRepository productRepository ;


	@Test
	void contextLoads() {
	}

	// see here we use the predefined methods in test below which has implementation in simpleJpaRepository class
	// which is extended by ProductRepository and hibernate just created SQL query using the entity fields below
	@Test
	void testRepository() {
		ProductEntity productEntity = ProductEntity.builder()
				.sku("nestle852")
				.title("Nestle Chocolate")
				.price(BigDecimal.valueOf(123.54))
				.quantity(12)
				.build() ;

		ProductEntity savedProductEntity = productRepository.save(productEntity) ;
		System.out.println(savedProductEntity);
	}


	// predefined method is used to create the query using  hibernate by passing the entity fields !!
//	@Test
//	void getRepository(){
//		List<ProductEntity> entities = productRepository.findAll() ;
//		System.out.println(entities);
//	}




//	// custom created methods are created and query derivation from method names by hibernate implementation below ->
	@Test
	void getRepository(){

//	    List<ProductEntity> entities = productRepository.findByTitle("Pepsi") ;
//		System.out.println(entities);


//		List<ProductEntity> entities = productRepository.findByCreatedAtAfter(
//		LocalDateTime.of( 2026 , 1 , 1 , 0,0,0 ) );
//		System.out.println(entities);



//		List<ProductEntity> entities = productRepository.findByQuantityAndPrice( 4 , BigDecimal.valueOf(133.24) ) ;
//		System.out.println(entities);



//		List<ProductEntity> entities = productRepository.findByQuantityGreaterThanAndPriceLessThan( 4 , BigDecimal.valueOf(133.24) ) ;
//		System.out.println(entities);


//		List<ProductEntity> entities = productRepository.findByTitleLike( "%Choco%" ) ;
//		System.out.println(entities);


		List<ProductEntity> entities = productRepository.findByTitleIgnoreCase( "Choco" ) ;
		System.out.println(entities);


	}


	// this is a unit test case we created custom manner using query methods defined in repository  !!  [ important ]
	// this method only returns single result value hence called unit test *********
	//	If no row matches, you get null.
	//	If more than one row matched, you would get IncorrectResultSizeDataAccessException.
	@Test
	void getSingleFromRepository() {
		Optional<ProductEntity> productEntity = (productRepository
//              	  .findByTitleAndPrice("Nestle Chocolate", BigDecimal.valueOf(123.54))) ;
				.findByTitleAndPrice("Pepsi", BigDecimal.valueOf(14.4)));

		productEntity.ifPresent(System.out::println);


	}







}
