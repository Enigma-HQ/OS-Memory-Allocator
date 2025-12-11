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
public class MemoryAllocator {
   ArrayList<Block> memory = new ArrayList<>();

 
    public MemoryAllocator(int[] sizes) {
        for (int s : sizes) {
            memory.add(new Block(s, true)); // initial blocks
        }
        
    }

    
    public void printMemory() {
        System.out.print("Memory: ");
        for (Block b : memory) {
            System.out.print(b + " "); // print to sting --> block
        }
        System.out.println("\n--------------------------------");
    } 
    
 private int getMin(ArrayList<Integer> indexes) {
    int minIndex = indexes.get(0);// initial value

    for (int i = 1; i < indexes.size(); i++) {
        int inde = indexes.get(i);
        if (memory.get(inde).size < memory.get(minIndex).size) {
            minIndex = inde;
        }
    }

    return minIndex;
}

    
    
private int bestplace(int processSize) {
    ArrayList<Integer> best = new ArrayList<>();

    for (int i = 0; i < memory.size(); i++) {
        Block b = memory.get(i);
        if (b.free && b.size >= processSize) {
            best.add(i); 
        }
    }

    if (best.size() == 0) return -1; // no suf place

    return getMin(best); 
}



public void firstFit(int... processes) {
    for (int processSize : processes) { // process
        System.out.println("\nALLOCATE " + processSize + " USING FIRST FIT");

        boolean allocated = false;

        for (int i = 0; i < memory.size(); i++) { // memory 
            Block b = memory.get(i); // [size, free]
            if (b.free && b.size >= processSize) {  // there is place ?
                if (b.size > processSize) {  // divide block 
                    Block remaining = new Block(b.size - processSize, true);
                    b.size = processSize;
                    b.free = false;
                    memory.add(i + 1, remaining);
                } else { // size === process size 
                    b.free = false;
                }

                System.out.println("Allocated at block " + i);
                printMemory();
                allocated = true;
                break; 
            }
        }

        if (!allocated) {
            System.out.println("NO FIT FOUND for process " + processSize);
        }
    }
}



public void bestFit(int... processes) {
    for (int processSize : processes) { // process
        System.out.println("\nALLOCATE " + processSize + " USING BEST FIT");

        int index = bestplace(processSize);

        if (index == -1) { // no suf place
            System.out.println("NO FIT FOUND for process " + processSize);
            continue;
        }

        Block b = memory.get(index); 

        if (b.size > processSize) {  // divide block
            Block remaining = new Block(b.size - processSize, true);
            b.size = processSize;
            b.free = false;
            memory.add(index + 1, remaining);
        } else { // size === process size
            b.free = false;
        }

        System.out.println("Allocated at block " + index);
        printMemory();
    }
}

}
    

