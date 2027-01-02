package operator.crossover;

import chromosome.*;
import java.util.Random;

/*
    OnePointCrossover memotong papan di satu titik acak, lalu menukar bagian setelah titik potong antara kedua parent.
    Papan dibaca seperti teks: dari kiri ke kanan, lalu dari baris atas ke bawah.

    Contoh (3x3, titik potong = 4):
    Parent A    Parent B        Anak A      Anak B
    o - .       . . o           o - .       . . o
    . . .       . . I      →    . . I       . . .
    . - o       o - .           o - .       . - o
    Anak A = 4 cell pertama dari A, sisanya dari B. Anak B = kebalikannya

    Cell fixed selalu aman karena isinya sama di kedua parent.
    Cell yang berdekatan biasanya tetap bersama, jadi hanya lollipop yang terkena garis potong yang bisa rusak.
    Lollipop yang rusak tidak diperbaiki di sini, tapi ditangani oleh fitness, selection, dan mutation.
*/
public class OnePointCrossover implements CrossoverOperator {

    @Override
    public Chromosome[] crossover(Chromosome a, Chromosome b, Random random) {
        GridChromosome gridA = (GridChromosome) a; //parent A, hanya dibaca
        GridChromosome gridB = (GridChromosome) b; //parent B, hanya dibaca

        //anak dimulai dari salinan parent, jadi parent aslinya tidak berubah
        GridChromosome childA = gridA.copy();
        GridChromosome childB = gridB.copy();

        int size = gridA.getSize(); //ukuran papan

        //titik potong acak dari 1 s.d. (size*size - 1), jadi kedua parent menyumbang minimal 1 cell
        int cut = 1 + random.nextInt(size * size - 1);

        for (int row = 0; row < size; row++) { //loop setiap baris
            for (int col = 0; col < size; col++) { //loop setiap kolom
                //row * size + col = urutan cell. Cell sebelum titik potong tidak perlu diubah karena anak sudah salinan parent
                if (row * size + col >= cut) { //cell ini ada setelah titik potong
                    childA.setGene(row, col, gridB.getGene(row, col)); //anak A mengambil dari parent B
                    childB.setGene(row, col, gridA.getGene(row, col)); //anak B mengambil dari parent A
                }
            }
        }

        return new Chromosome[]{childA, childB}; //kembalikan kedua anak
    }
}
