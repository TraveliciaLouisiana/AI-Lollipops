package operator.crossover;

import java.util.Random;
import chromosome.*;
import operator.Cell;

/*

pseudocode:
crossover(A, B):
    childA = copy of A
    childB = copy of B

    // 1. every cell starts as its own group
    group[row][col] = row * size + col

    // 2. put the two cells of each lollipop in the same group
    for each parent (A, then B):
        used = all false
        for each cell that is a circle:
            find a neighbour that completes it and isn't used yet
                (I above/below, or - left/right)
            if found:
                mark the circle and the stick as used
                merge their two groups into one

    // 3. flip one coin per group
    swap[g] = random true/false for every group g

    // 4. swap whole groups between the children
    for each cell:
        if swap[group[row][col]]:
            childA takes this cell from B
            childB takes this cell from A

    return {childA, childB}
*/

public class LollipopCrossover implements CrossoverOperator {

    private static final int[][] DIRS = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}}; // up, down, left, right

    @Override
    public Chromosome[] crossover(Chromosome a, Chromosome b, Random random) {
        // cast
        GridChromosome gridA = (GridChromosome) a; 
        GridChromosome gridB = (GridChromosome) b; 

        //anak dimulai dari salinan parent, jadi parent aslinya tidak berubah
        GridChromosome childA = gridA.copy();
        GridChromosome childB = gridB.copy();
        int size = gridA.getSize();

        int[][] group = new int[size][size];
        groupLollipops(gridA, group);
        groupLollipops(gridB, group);

        //crossover
        boolean[] swap = new boolean[size * size];
        for(int i = 0; i < swap.length; i++) {
            swap[i] = random.nextBoolean();
        }

        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {
                if (swap[group[row][col]]) { //check jika grup ini akan ditukar
                    childA.setGene(row, col, gridB.getGene(row, col)); 
                    childB.setGene(row, col, gridA.getGene(row, col));
                }
            }
        }

        return new Chromosome[]{childA, childB};
    }

    private static void groupLollipops(GridChromosome grid, int[][] group) {

    }

    private static void mergeGroups(int[][] group, int groupFrom, int groupTo) {

    }

    //bagian yang melengkapi lollipop di arah d, atau EMPTY kalau tidak ada
    private static int matchingPart(int cell, int direction) {
        boolean vertical = direction < 2; //arah atas/bawah
        if (cell == Cell.CIRCLE) { //circle butuh stick yang searah
            return vertical ? Cell.VERTICAL : Cell.HORIZONTAL;
        }
        if (cell == Cell.HORIZONTAL) { //stick horizontal butuh circle di kiri/kanan
            return vertical ? Cell.EMPTY : Cell.CIRCLE;
        }
        if (cell == Cell.VERTICAL) { //stick vertikal butuh circle di atas/bawah
            return vertical ? Cell.CIRCLE : Cell.EMPTY;
        }
        return Cell.EMPTY; //cell kosong tidak punya pasangan
    }
}
