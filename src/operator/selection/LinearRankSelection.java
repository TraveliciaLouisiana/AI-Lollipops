package operator.selection;

import ga.Individual;
import java.util.List;
import java.util.Random;

/*
    LinearRankSelection mirip roulette, tapi besar potongannya dihitung dari peringkat, bukan dari nilai fitness.
    Populasi terurut dari fitness terbesar

    Rumus Baker: peluang = (SP - (2 * SP - 2) * rank / (N - 1)) / N
    SP = selective pressure, N = jumlah individu, rank = peringkat (0 untuk yang terbaik)

    Contoh (N = 5, SP = 1.5): peluang dari terbaik ke terburuk = 30%, 25%, 20%, 15%, 10%

    SP mengatur seberapa condong ke kandidat terbaik: 1 = semua peluang sama, 2 = yang terburuk tidak pernah terpilih.
    Peluangnya tetap sama walaupun nilai fitness berdekatan atau ada satu kandidat yang jauh lebih baik,
    tapi akibatnya method ini tidak memperhitungkan seberapa besar selisih fitness-nya.
*/
public class LinearRankSelection implements SelectionOperator {

    private final double selectivePressure; //1 = semua peluang sama, 2 = paling condong ke yang terbaik

    public LinearRankSelection(double selectivePressure) {
        //di luar 1 sampai 2, peluangnya bisa jadi negatif (ditulis dengan ! supaya NaN juga ditolak)
        if (!(selectivePressure >= 1 && selectivePressure <= 2)) {
            throw new IllegalArgumentException("selective pressure harus antara 1 dan 2");
        }
        this.selectivePressure = selectivePressure; //simpan nilainya
    }

    @Override
    public Individual select(List<Individual> population, Random random) {
        int size = population.size(); //jumlah individu di populasi
        if (size == 1) { //hanya ada satu pilihan, sekaligus mencegah pembagian dengan 0
            return population.get(0);
        }

        double target = random.nextDouble(); //titik acak antara 0 dan 1
        double cumulative = 0.0; //jumlah peluang sejauh ini

        for (int rank = 0; rank < size; rank++) { //rank 0 = individu terbaik
            double position = (double) rank / (size - 1); //0 untuk yang terbaik, 1 untuk yang terburuk
            double probability = (selectivePressure - (2 * selectivePressure - 2) * position) / size; //rumus Baker
            cumulative += probability; //tambahkan ke jumlah peluang
            if (cumulative >= target) { //titik acak jatuh di bagian individu ini
                return population.get(rank);
            }
        }

        return population.get(size - 1); //jaga-jaga kalau pembulatan bikin jumlahnya sedikit di bawah 1
    }
}
