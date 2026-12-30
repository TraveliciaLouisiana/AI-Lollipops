package operator.crossover;

import chromosome.Chromosome;
import java.util.Random;

public interface CrossoverOperator {
    //mengembalikan dua anak baru, parent tidak boleh diubah.
    Chromosome[] crossover(Chromosome a, Chromosome b, Random random);
}
