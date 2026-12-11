package com.codingShuffle.Springboot0to100.module3_HospitalManagementSystem.dto;

// [L5] Interface projection: we declare ONLY getters.
// At runtime Spring Data creates a PROXY object that implements this interface.
// Each getter is matched to a query ALIAS with the same property name:
//     getId() <- "as id",  getName() <- "as name",  getEmail() <- "as email"
// No setters -> read-only view. No useful toString() -> print using the getters.
public interface IPatientInfo {

    Long getId() ;
    String getName() ;
    String getEmail() ;

}
