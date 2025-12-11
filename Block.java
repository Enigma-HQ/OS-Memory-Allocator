/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package memoryalocation;

/**
 *
 * @author Fares Mohamed
 */
public class Block {
  int size;
    boolean free;

        public Block(int size ,  boolean free) {
            this.size= size ;
            this.free =free;
        }
@Override
    public String toString() {
        return "[" + size + (free ? " free" : " alloc") + "]";
    }
    
    
}
