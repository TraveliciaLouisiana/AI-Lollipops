package operator.selection;

import ga.Individual;
import java.util.List;
import java.util.Random;

/*
    TournamentSelection memilih parent lewat pertandingan kecil: ambil k kandidat acak, yang fitness-nya paling tinggi menang.
    Kandidat yang sama boleh terpilih lebih dari sekali dalam satu turnamen.

    Contoh (k = 3): terpilih D, B, E → B menang karena fitness-nya paling tinggi di antara ketiganya

    Method ini hanya melihat siapa yang lebih baik, bukan seberapa jauh selisihnya,
    sehingga tetap bisa membedakan kandidat walaupun nilai fitness-nya berdekatan.
    Semakin besar k, semakin kecil peluang kandidat lemah untuk menang, tapi variasi populasi lebih cepat hilang.
    Jika k = 1, pemilihannya sepenuhnya acak.
*/
public class TournamentSelection implements SelectionOperator {

    private final int k; // jumlah peserta turnamen

    public TournamentSelection(int k) {
        // turnamen minimal harus ada satu peserta dong
        if (k < 1) {
            throw new IllegalArgumentException("ukuran turnamen harus minimal 1");
        }
        this.k = k; // simpan jumlah pesertanya
    }

    @Override
    public Individual select(List<Individual> population, Random random) {
        // comot k kandidat acak, pegang yang fitness-nya paling tinggi sejauh ini
        Individual best = null;
        for (int i = 0; i < k; i++) {
            Individual candidate = population.get(random.nextInt(population.size())); // satu peserta acak
            // juaranya cuma ganti kalau kandidat beneran lebih bagus (kalau seri, juara lama tetap)
            // compareTo negatif artinya candidate urut lebih dulu, yaitu fitness-nya lebih besar
            if (best == null || candidate.compareTo(best) < 0) {
                best = candidate; // juara baru
            }
        }
        return best; // juara turnamen jadi parent
    }
}
