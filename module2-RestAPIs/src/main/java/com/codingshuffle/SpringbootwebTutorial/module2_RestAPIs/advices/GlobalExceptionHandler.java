package com.codingshuffle.SpringbootwebTutorial.module2_RestAPIs.advices;


import com.codingshuffle.SpringbootwebTutorial.module2_RestAPIs.exceptions.ResourceNotFoundException;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;



/**
 * Global exception handler for the whole project.

 * Instead of writing try-catch or separate handlers in every controller, all
 * exception handling lives in this one class. Whenever a controller (or any
 * layer below it) throws an exception, Spring looks here for a matching
 * @ExceptionHandler method and returns its response to the client.

 * Benefit: every error response has the same structure (ApiError), so the
 * API behaves consistently.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    // Handles "resource not found" cases (for example, no employee with the given id).
    //
    // This handler is written in a generic way so it works for any resource:
    // 1. It handles ResourceNotFoundException, not an employee-specific exception.
    // 2. It returns our custom ApiError object instead of a plain String,
    //    so the client gets structured error details (status + message).
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiResponse<?>> handleEmployeeNotFound( ResourceNotFoundException exception) {

        // Old way: returned only a plain text message, with no structure.
//        return new ResponseEntity<>( "Resource not found" , HttpStatus.NOT_FOUND ) ;

        // Better way: wrap the status and message inside the ApiError class.
        ApiError apiError = ApiError.builder()
                .status(HttpStatus.NOT_FOUND)
                .message( exception.getMessage())   // message given when the exception was thrown
                .build() ;

        return buildErrorResponseEntity(apiError) ;

    }


    // Fallback handler: catches any exception that has no more specific handler.
    // It returns a 500 Internal Server Error with the exception's own message.
    //
    // Spring always picks the MOST SPECIFIC matching handler first, so
    // ResourceNotFoundException and MethodArgumentNotValidException are still
    // handled by their own methods and only reach this one if nothing else matches.
    @ExceptionHandler( Exception.class)
    public ResponseEntity<ApiResponse<?>> handleInternalServerError( Exception exception) {

        ApiError apiError = ApiError.builder()
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .message( exception.getMessage())
                .build() ;

        return  buildErrorResponseEntity(apiError) ;

    }



    // NOTE -> Learn when to use which exception class. Choosing the right
    // exception for each situation is the real skill; do not just copy the code.




    // Handles input validation failures (for example, when @Valid fails on a
    // request body because of annotations like @NotNull or @Size).
    //
    // Without this handler, the generic Exception handler above would return
    // Spring's default message, which is long and hard to read. This custom
    // handler returns a clean message plus the list of individual field errors.
    @ExceptionHandler( MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<?>> handleInputValidationErrors( MethodArgumentNotValidException exception ) {

        // Collect the error message of every failed validation into one list.
        // These are the messages written in the validation annotations,
        // for example @NotNull(message = "Name cannot be empty").
        List<String>  errors = exception.
                getBindingResult()
                .getAllErrors()
                .stream()
                .map(DefaultMessageSourceResolvable::getDefaultMessage)
                .toList();



        // Use the custom ApiError class to send these errors back in a user-friendly way.

        // Way 1 (commented out): convert the whole list into one String and use it as
        // the message. It works, but the client gets a single text like "[msg1, msg2]",
        // which is harder to read and process.
//        ApiError apiError = ApiError.builder()
//                .status(HttpStatus.BAD_REQUEST)
//                .message( errors.toString() )
//                .build() ;
//



        // Way 2 (used here, better): keep a short general message and send the
        // error messages as a proper list in the subErrors field. The client
        // can then read or display each validation error separately.
        ApiError apiError = ApiError.builder()
                .status(HttpStatus.BAD_REQUEST)
                .message("Input Validation Failed ")
                .subErrors(errors)                       // list of individual validation messages
                .build() ;



        return buildErrorResponseEntity(apiError) ;
    }


    // Exception handler uses the same wrapper( apiResponse<?> )  as we defined to transform the api response
    // means same wrapper format is used when apiError occurs and handled here as when apiResponse is correct and handled by ResponseHandler ( important )
    private ResponseEntity<ApiResponse<?>> buildErrorResponseEntity(ApiError apiError) {
        return new ResponseEntity<>( new ApiResponse<>( apiError) , apiError.getStatus() );
    }


}