/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package memoryalocation;

import java.util.ArrayList;

/**
 *
 * @author Fares Mohamed
 */
public class MemoryAlocation {
 

    public static void main(String[] args) {
        MemoryAllocator memoery = new MemoryAllocator(
                new int[]{50, 150, 100, 200,100}
        );
  
     memoery.printMemory();
     memoery.bestFit(10,100,120,20,40,140,180,80); 

     
    }
    
}
