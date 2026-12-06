package com.codingshuffle.SpringbootwebTutorial.module2_RestAPIs.Practice;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

// we are learning the Streams , the lambda expressions here !!
// also implementation Sorting , filtering using stream methods !!
// also write code for List , Set and Map implementation of Streams !!
// lambda expressions are introduced in java 8 !!
public class StreamPracticeTest {

    public static void main(String[] args) {


        // LEARNING LAMBDA EXPRESSIONS HERE >>>>>
    //        // tedious way of creating an instance of class that implements specific interface
    //        // old way -> but still useful if interface have more than one method defined
    //        Walkable obj = new Walkfast() ;
    //        obj.walk(8 , true ) ;


            // for functional interface -> better way to create their instance is lambda expressions

    //      // so what problem lambda expressions solve is shown here ...
    //      // not use that way ************
    //            Walkable obj = new Walkable() {   // anonymous class is created than make a instance of it
    //                @Override
    //                public int walk(int steps) {
    //                    return 0;
    //                }
    //            } ;


    //       // new way *** the lambda expression to implement the instance of functional interface
    //       // without needing any class( outside or anonymous ) to implement the interface's method !!
    //            Walkable obj = ( int steps , boolean isEnabled  ) -> {
    //                System.out.print( "Walking fast " + steps + " steps ");
    //                return 2*steps ;
    //            };
    //


    //        // short form to write -> lambda expressions ......
    //            Walkable obj = ( steps , isEnabled  ) -> {
    //                System.out.print( "Walking fast " + steps + " steps ");
    //                return 2*steps ;
    //            };
    //
    //        // more short form -> no need to define body for single line body
    //            Walkable obj2 = (steps, isEnabled) -> 4*steps ;






        // LEARNING STREAM >>>>>>
        // NOTES -> Prefer a method reference whenever a lambda simply forwards its arguments unchanged
        // to a single existing method—as long as doing so makes the stream pipeline easier to read.

        List<String> fruits = List.of("Apple" , "Banana" , "Kiwi") ;

           // list implementation using streams...
            List<Integer> fruitsList = fruits
                   .stream()
                   .map(fruit -> fruit.length())
                   .collect(Collectors.toList());

            System.out.println(fruitsList);



            // set implementation using streams -> set removes duplicates if any exits...
            Set<Integer> fruitSet = fruits
                    .stream()
                    .map(fruit -> fruit.length())
                    .collect(Collectors.toSet());

            System.out.println(fruitSet);



            // map implementation using streams -> key-value pair structure and method reference over lambda implementation ...
            Map< String , Integer> fruitsMap = fruits
                    .stream()
    //                .map( fruit -> fruit.length())
                    .collect(Collectors.toMap(
                            fruit -> fruit ,

    //                      fruit -> fruit.length()
                            String :: length                  // same mean as above commented lambda

                    ));
            System.out.println(fruitsMap);








//      // stream construction , streams has unidirectional flow
//        Stream<String> stream = fruits.stream() ;


          // demo stream
//        // once stream is defined and used we cannot use it again as it is closed !!
//        // closed to prevent Memory leaks !!
//        stream.forEach( ( fruit ) -> {
//            System.out.println(fruit);
//        });
//
//

//        // we have a lot of methods used for various purposes in streams like below ->
//        // below stream is used to get length of all the stream elements and after use this stream it is closed automatically !!
//        // NOTE -> WRITE ALL THE METHODS USED IN SEPARATE LINES ARE USEFUL -> to commment out some and others are working fine ( great practice to write stream code )
//        stream
//                .filter( fruit -> fruit.length() < 6 )
//                .sorted()
////                .map( fruit -> fruit.length() )
////                .map(fruitLength -> 2*fruitLength )
////                .forEach(fruit -> System.out.println(fruit))    // below same implementation using the METHOD REFERENCE !!
//                . forEach( System.out:: println ) ;





    }
}


@FunctionalInterface     // means this interface has only one method defined inside it
interface Walkable {

    int walk( int steps , boolean isEnabled ) ;
}




// with lambda expression this definition is not needed .........
//class Walkfast implements  Walkable {
//
//    @Override
//    public int walk(int steps) {
//        System.out.print( "Walking fast " + steps + " steps ");
//        return 2*steps ;
//    }
//}
