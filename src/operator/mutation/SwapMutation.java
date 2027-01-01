package operator.mutation;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import chromosome.*;

/*
    SwapMutation akan mempengaruhi semua cell di grid tersebut untuk dicheck apakah bisa dimutasi atau tidak
    Kemudian jika dimutasi, maka cell tersebut akan menukarkan posisinya dengan cell lain dengan nilai yang berbeda dan tidak fixed.
    Method ini memiliki variasi paling sedikit karena hanya menukar posisi cell yang sudah ada, sehingga tidak ada cell baru yang muncul.
    Kemungkinan akan mengswap cell yang sudah pernah di swap yang sama. walaupun peluangnya sangat minim.
*/
public class SwapMutation implements MutationOperator {
    @Override
    public void mutate(Chromosome child, double pm, Random random) {
        GridChromosome grid = (GridChromosome) child; //engine mengirim Chromosome, isinya GridChromosome (objek yang sama)
        
        //mendapatkan ukuran papan
        int size = grid.getSize();

        //loop untuk semua cell yang ada di genes tersebut
        for (int row = 0; row < size; row++) { //loop increment row
            for (int col = 0; col < size; col++) { //loop increment col
                // jika cell tersebut masih bisa diubah (bukan initial puzzle), dan peluang random mutasi masih didalam pm
                if(!grid.isFixed(row, col) && random.nextDouble() < pm){ 
                    //mengumpulkan semua cell yang bisa ditukar dengan cell ini
                    List<int[]> candidates = findCandidates(grid, row, col);

                    //kalau tidak ada cell yang bisa ditukar, cell ini dilewati
                    if(!candidates.isEmpty()){
                        int[] target = candidates.get(random.nextInt(candidates.size())); //pilih satu cell secara acak
                        int swapRow = target[0]; //row cell yang akan ditukar
                        int swapCol = target[1]; //col cell yang akan ditukar

                        //menukar value cell tersebut dengan cell lain
                        int temp = grid.getGene(row, col);
                        grid.setGene(row, col, grid.getGene(swapRow, swapCol)); //set current gene ke cell yang akan di swap
                        grid.setGene(swapRow, swapCol, temp); //set cell yang akan di swap ke current gene
                    }
                }
            }
        }
    }

    //mencari semua cell yang tidak fixed dan nilainya berbeda dari cell (row, col)
    private static List<int[]> findCandidates(GridChromosome grid, int row, int col) {
        List<int[]> candidates = new ArrayList<>(); //menyimpan posisi {row, col} yang bisa ditukar
        for (int r = 0; r < grid.getSize(); r++) { //loop setiap baris
            for (int c = 0; c < grid.getSize(); c++) { //loop setiap kolom
                //nilainya harus berbeda, jadi cell itu sendiri otomatis tidak ikut
                if (!grid.isFixed(r, c) && grid.getGene(r, c) != grid.getGene(row, col)) {
                    candidates.add(new int[]{r, c}); //simpan posisinya
                }
            }
        }
        return candidates; //kembalikan semua calon pasangan
    }
}
