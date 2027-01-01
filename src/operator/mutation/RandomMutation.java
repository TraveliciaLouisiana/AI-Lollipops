package operator.mutation;

import chromosome.*;
import operator.Cell;
import java.util.Random;

/*
    RandomMutation akan mempengaruhi semua cell di grid tersebut untuk dicheck apakah bisa dimutasi atau tidak
    Jika dimutasi, maka cell tersebut akan berubah menjadi salah satu nilai acak yang berbeda dari nilai sebelumnya 
    misal, dari lingkaran menjadi antara batang vertikal, batang horizontal, atau kosong.
    Method ini memiliki variasi paling banyak karena bisa mengubah cell menjadi nilai acak yang berbeda
*/
public class RandomMutation implements MutationOperator {

    @Override
    public void mutate(Chromosome child, double pm, Random random) {
        GridChromosome grid = (GridChromosome) child; //engine mengirim Chromosome, isinya GridChromosome (objek yang sama)
        for (int row = 0; row < grid.getSize(); row++) { //loop setiap baris
            for (int col = 0; col < grid.getSize(); col++) { //loop setiap kolom
                if (!grid.isFixed(row, col) && random.nextDouble() < pm) { //cell boleh diubah dan kena peluang
                    resetCell(grid, row, col, random); //reset acak
                }
            }
        }
    }

    //mengganti isi cell dengan nilai acak yang berbeda dari nilai sekarang
    static void resetCell(GridChromosome grid, int row, int col, Random random) {
        int newCell = (grid.getGene(row, col) + 1 + random.nextInt(Cell.VALUE_COUNT - 1)) % Cell.VALUE_COUNT; //geser 1-3 langkah, jadi pasti berubah
        grid.setGene(row, col, newCell); //simpan nilai baru
    }
}
