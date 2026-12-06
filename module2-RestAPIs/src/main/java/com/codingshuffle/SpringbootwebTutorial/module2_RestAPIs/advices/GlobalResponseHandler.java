package com.codingshuffle.SpringbootwebTutorial.module2_RestAPIs.advices;

import org.jspecify.annotations.Nullable;
import org.springframework.core.MethodParameter;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.StringHttpMessageConverter;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;


//  default, @RestControllerAdvice applies to any controller, including @Controller and @RestController.
//  Use attributes of the annotation to apply more specific filtering criteria.
// provides the SUCCESSFUL WRAPPED RESPONSES
@RestControllerAdvice
public class GlobalResponseHandler implements ResponseBodyAdvice<Object>{

    @Override
    public boolean supports(MethodParameter returnType,
                            Class<? extends HttpMessageConverter<?>> converterType) {
        return !StringHttpMessageConverter.class.isAssignableFrom(converterType);              // apply to all controllers
    }


    @Override
    public @Nullable Object beforeBodyWrite(@Nullable Object body, MethodParameter returnType, MediaType selectedContentType, Class selectedConverterType, ServerHttpRequest request, ServerHttpResponse response) {
        if( body instanceof ApiResponse<?> ) { // avoid double Wrapping ***
            return body;
        }
        return new ApiResponse<>(body) ;
    }
}
