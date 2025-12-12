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
    
enum FitType {  
    BEST,
    WORST
}

    
    public void printMemory() {
        System.out.print("Memory: ");
        for (Block b : memory) {
            System.out.print(b + " "); // print to sting --> block
        }
        System.out.println("\n--------------------------------");
    } 
    
private int findPlace(int processSize, FitType type) {

    ArrayList<Integer> allowed = new ArrayList<>();

    // collect valid indexes
    for (int i = 0; i < memory.size(); i++) {
        Block b = memory.get(i);
        if (b.free && b.size >= processSize) {
            allowed.add(i);
        }
    }

    if (allowed.size() == 0) return -1;

    int bestIndex = allowed.get(0);

    for (int i = 1; i < allowed.size(); i++) {
        int inde = allowed.get(i);

        if (type == FitType.BEST) {
              // smalest size of index for best case 
            if (memory.get(inde).size < memory.get(bestIndex).size) {
                bestIndex = inde;
            }
        }
        else if (type == FitType.WORST) {
              // largest size of index  for worth case
            if (memory.get(inde).size > memory.get(bestIndex).size) {
                bestIndex = inde;
            }
        }
    }

    return bestIndex;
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

        int index = findPlace(processSize, FitType.BEST);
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


public void worthtFit(int... processes) {
    for (int processSize : processes) { // process
        System.out.println("\nALLOCATE " + processSize + " USING WORTH FIT");

     int index = findPlace(processSize, FitType.WORST);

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
    

