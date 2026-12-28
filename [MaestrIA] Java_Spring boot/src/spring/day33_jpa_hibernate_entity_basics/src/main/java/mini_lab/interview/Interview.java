package mini_lab.interview;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class Interview {
    /*10,33,44,77,88,99,100,1,2,8,3,5

    10>33 ... 10 > 1

    pos(10) = 1
    pos(1) = 10
    */


    public static void swap(List<Integer> lI,Integer s, Integer d, Integer numS, Integer numD){
        System.out.println("\nBefore: "+lI.get(s)+" " +lI.get(d));
        lI.set(s,numD);
        lI.set(d,numS);
        System.out.println("\nAfter: "+lI.get(s)+" " +lI.get(d));
    }

    public static void main(String[] args) {
        List<Integer> lI = Arrays.asList(10, 33, 44, 77, 88, 99, 100, 1, 2, 8, 3, 5);
        Integer i,j;

        System.out.println("Before the sort:");
        for(Integer n: lI){
            System.out.print(n+" ,");
        }
        System.out.print("\n");

        for(i=0;i<lI.size()-1;i++){
            for(j=i+1;j<lI.size();j++) {
                Integer current = lI.get(i);
                Integer next = lI.get(j);
                if (current > next){
                    swap(lI,i,j,current,next);
                }
            }
        }

        System.out.println("After the sort:");
        for(Integer n: lI){
            System.out.print(n+" ,");
        }
        System.out.print("\n");


    }



}
