package com.codingShuffle.JpaTutorial.module3_jpaTuts.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

// entity annotation tells to hibernate that this POJO class is used to create the corresponding table in db by orm mapping !!
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@Table(
        name = "Product_Table" ,
        uniqueConstraints = {
                @UniqueConstraint( name = "sku_unique" , columnNames = {"sku"}),
                @UniqueConstraint( name = "title_price_unique" , columnNames = {"title_x" , "price"})
        },
        indexes = {
                @Index( name = "sku_index" , columnList = "sku")
        }
)
public class ProductEntity {

    @Id
    @GeneratedValue( strategy = GenerationType.IDENTITY  )
    private Long id ;

    @Column(nullable = false , length = 20 )
    private String sku ;

    @Column( name = "title_x" )
    private String title ;

    private BigDecimal price ;

    private Integer quantity ;


    // @CreationTimestamp only sets the timestamp when saving via Hibernate/JPA.
    // Adding a DB-level DEFAULT prevents "Field 'created_at' doesn't have a default value"
    // when running raw SQL INSERT queries directly in tools like DBeaver.
    @CreationTimestamp
    @Column(columnDefinition = "DATETIME(6) DEFAULT CURRENT_TIMESTAMP(6)")
    private LocalDateTime  createdAt ;


    // @UpdateTimestamp only updates the timestamp when modifying records through Java/Hibernate.
    // Adding a DB-level DEFAULT prevents raw SQL INSERT failures, while ON UPDATE ensures
    // MySQL automatically refreshes the timestamp even if a row is edited directly in SQL
    @UpdateTimestamp
    @Column(columnDefinition = "DATETIME(6) DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6)")
    private LocalDateTime updatedAt ;
}
