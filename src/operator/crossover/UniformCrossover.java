package operator.crossover;

import chromosome.*;
import java.util.Random;

/*
    UniformCrossover melempar koin untuk setiap cell, untuk menentukan cell itu diambil dari parent yang mana.
    Anak A mengambil dari parent yang terpilih, anak B mengambil dari parent yang satunya.

    Contoh (3x3):
    Parent A    Parent B    Koin         Anak A      Anak B
    o - .       . . o       A B A        o . .       . - o
    . . .       . . I       B A B   →    . . I       . . .
    . - o       o - .       A A B        . - .       o - o

    Cell fixed selalu aman karena isinya sama di kedua parent.
    Campurannya lebih banyak daripada one-point, tapi lollipop lebih mudah rusak
    karena circle dan stick-nya bisa diambil dari parent yang berbeda.
    Lollipop yang rusak tidak diperbaiki di sini, tapi ditangani oleh fitness, selection, dan mutation.
*/
public class UniformCrossover implements CrossoverOperator {

    @Override
    public Chromosome[] crossover(Chromosome a, Chromosome b, Random random) {
        GridChromosome gridA = (GridChromosome) a; //parent A, hanya dibaca
        GridChromosome gridB = (GridChromosome) b; //parent B, hanya dibaca

        //anak dimulai dari salinan parent, jadi parent aslinya tidak berubah
        GridChromosome childA = gridA.copy();
        GridChromosome childB = gridB.copy();

        int size = gridA.getSize(); //ukuran papan

        for (int row = 0; row < size; row++) { //loop setiap baris
            for (int col = 0; col < size; col++) { //loop setiap kolom
                //lempar koin: true = tetap seperti salinan parent masing-masing, false = ditukar
                if (!random.nextBoolean()) { //hasil koin false, jadi cell ini ditukar
                    childA.setGene(row, col, gridB.getGene(row, col)); //anak A mengambil dari parent B
                    childB.setGene(row, col, gridA.getGene(row, col)); //anak B mengambil dari parent A
                }
            }
        }

        return new Chromosome[]{childA, childB}; //kembalikan kedua anak
    }
}
