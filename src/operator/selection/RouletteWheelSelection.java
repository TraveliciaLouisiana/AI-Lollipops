package operator.selection;

import ga.Individual;
import java.util.List;
import java.util.Random;

/*
    RouletteWheelSelection memilih parent seperti memutar roda: makin besar fitness, makin besar potongan rodanya.
    Peluang terpilih = fitness kandidat / total fitness populasi (fitness wajib positif)

    Contoh: fitness A = 0.5, B = 0.3, C = 0.2 → peluangnya 50%, 30%, 20%
    Jika titik acaknya 0.6, maka B terpilih karena potongan B ada di antara 0.5 dan 0.8

    Kelemahannya, jika nilai fitness berdekatan, semua potongan hampir sama besar sehingga pemilihannya hampir acak.
    Sebaliknya, jika ada satu kandidat yang jauh lebih baik, kandidat itu bisa mendominasi populasi.
*/
public class RouletteWheelSelection implements SelectionOperator {

    @Override
    public Individual select(List<Individual> population, Random random) {
        // jumlahin semua fitness
        double totalFitness = 0.0;
        for (Individual individual : population) {
            totalFitness += individual.fitness(); // tambahin fitness individu ini
        }

        // jaga-jaga kalau total fitness-nya aneh pilih acak biasa aja
        if (totalFitness <= 0.0 || !Double.isFinite(totalFitness)) { // nol, negatif, tak hingga, atau NaN
            return population.get(random.nextInt(population.size()));
        }

        // spin the roulette, ambil titik acak antara 0 sampai total fitness
        double target = random.nextDouble() * totalFitness;

        // cek potongan roulette satu-satu; yang potongannya kena target, dia yang menang
        double cumulativeFitness = 0.0;
        for (Individual individual : population) {
            cumulativeFitness += individual.fitness(); // geser ke ujung potongan individu ini
            if (cumulativeFitness >= target) {
                return individual; // target jatuh di potongan ini
            }
        }

        // jaga-jaga kalau pembulatan floating point bikin target sedikit kelewatan dari jumlah kumulatif
        return population.get(population.size() - 1);
    }
}
