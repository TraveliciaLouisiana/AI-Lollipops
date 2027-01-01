package operator.crossover;

import java.util.Random;
import chromosome.*;
import puzzle.Cell;
import static puzzle.LollipopRules.DIRS; //arah tetangga: atas, bawah, kiri, kanan
import static puzzle.LollipopRules.isInside; //cek posisi ada di dalam papan
import static puzzle.LollipopRules.matchingPart; //bagian yang melengkapi lollipop di arah d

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
        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {
                group[row][col] = row * size + col; //setiap cell mulai sebagai grupnya sendiri
            }
        }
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

    //menggabungkan circle dan stick dari setiap lollipop di grid ke grup yang sama
    private static void groupLollipops(GridChromosome grid, int[][] group) {
        int size = grid.getSize(); //ukuran papan
        boolean[][] used = new boolean[size][size]; //true jika cell sudah jadi bagian satu lollipop

        for(int row = 0; row < size; row++) {
            for(int col = 0; col < size; col++) {
                int cell = grid.getGene(row, col); //isi cell ini
                if(cell != Cell.CIRCLE || used[row][col]) {
                    continue; //lollipop dicari dari circle, dan circle hanya boleh dipakai sekali
                }

                //check matching part di tetangga
                for(int i = 0; i < DIRS.length; i++) {
                    int neighbourRow = row + DIRS[i][0]; //baris tetangga
                    int neighbourCol = col + DIRS[i][1]; //kolom tetangga

                    if(!isInside(size, neighbourRow, neighbourCol)) {
                        continue; //tetangga di luar papan
                    }
                    if(used[neighbourRow][neighbourCol]) {
                        continue; //stick ini sudah dipakai lollipop lain
                    }

                    int neighbourCell = grid.getGene(neighbourRow, neighbourCol); //isi cell tetangga
                    if(matchingPart(cell, i) == neighbourCell) { //stick searah yang melengkapi circle ini
                        used[row][col] = true; //tandai circle sudah dipakai
                        used[neighbourRow][neighbourCol] = true; //tandai stick sudah dipakai
                        mergeGroups(group, group[neighbourRow][neighbourCol], group[row][col]); //satukan grup keduanya
                        break; //satu circle hanya punya satu stick
                    }
                }
            }
        }
    }

    //memindahkan semua cell di grup groupFrom ke grup groupTo
    private static void mergeGroups(int[][] group, int groupFrom, int groupTo) {
        if(groupFrom == groupTo) {
            return; //sudah satu grup
        }
        for(int row = 0; row < group.length; row++) {
            for(int col = 0; col < group.length; col++) {
                if(group[row][col] == groupFrom) {
                    group[row][col] = groupTo; //pindahkan ke grup tujuan
                }
            }
        }
    }
}
