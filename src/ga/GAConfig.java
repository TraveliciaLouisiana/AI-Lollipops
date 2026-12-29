package ga;

//hyperparameter GA
public record GAConfig(int populationSize, double crossoverRate, double mutationRate, int elitismPercent, int maxEvaluations, long seed) {

    public GAConfig {
        if (populationSize < 2 || maxEvaluations < populationSize || crossoverRate < 0 || crossoverRate > 1 || mutationRate < 0 || mutationRate > 1 || elitismPercent < 0 || elitismPercent >= 100) {
            throw new IllegalArgumentException("konfigurasi GA tidak valid");
        }
    }

    //hitung jumlah individu terbaik yang dipertahankan ke generasi berikutnya (pembulatan hasil kebawah)
    public int eliteCount() {
        return populationSize * elitismPercent / 100;
    }

    //hitung jumlah maksimum generasi berdasarkan batas evaluasi fitness (Setiap generasi hanya mengevaluasi individu baru, tidak termasuk individu elite)
    public int maxGenerations() {
        return (maxEvaluations - populationSize) / (populationSize - eliteCount());
    }
}
