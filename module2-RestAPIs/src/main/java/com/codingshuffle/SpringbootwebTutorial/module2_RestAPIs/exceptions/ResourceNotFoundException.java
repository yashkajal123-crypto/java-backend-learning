package com.codingshuffle.SpringbootwebTutorial.module2_RestAPIs.exceptions;



public class ResourceNotFoundException extends RuntimeException{
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
