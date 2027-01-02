package ga;

import chromosome.Chromosome;
import chromosome.GridChromosome;
import puzzle.LollipopRules;

//class Fitness untuk menghitung nilai fitness chromosome
public class Fitness {

    //private constructor agar kelas lain tidak membuat objek Fitness secara langsung karena method hanya static
    private Fitness(){}

    //method untuk menghitung nilai fitness berdasarkan jumlah pelanggaran aturan pada chromosome
    public static double calculateFitness(Chromosome chromosome){
        //memastikan chromosome tidak kosong 
        if(chromosome == null){
            throw new IllegalArgumentException("Chromosome tidak boleh null");
        }

        //memastikan chromosome menggunakan bentuk GridChromosome
        if(!(chromosome instanceof GridChromosome)){
            throw new IllegalArgumentException("Chromosome harus berupa GridChromosome");
        }

        //mengubah chromosome menjadi GridChromosome agar isi papan bisa diperiksa
        GridChromosome grid = (GridChromosome) chromosome;

        //memastikan struktur chromosome benar
        if(!grid.isValidStructure()){
            return 0.0; //struktur salah mendapatkan fitness 0
        }

        //mengambil isi papan dari chromosome dalam bentuk array 2 dimensi
        int[][] genes = grid.getGenes();

        //menghitung jumlah pelanggaran aturan pada papan
        int violations = LollipopRules.countFinalViolations(genes);

        //mengubah jumlah pelanggaran menjadi nilai fitness
        //semakin sedikit pelanggaran, semakin tinggi fitness
        return 1.0 / (1 + violations); //fitness = 1/(1+pelanggaran)
    }
}
