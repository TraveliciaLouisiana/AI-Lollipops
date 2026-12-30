package ga;

import chromosome.Chromosome;
import operator.crossover.CrossoverOperator;
import operator.mutation.MutationOperator;
import operator.selection.SelectionOperator;

import java.util.*;
import java.util.function.*;

//class untuk mengatur proses GA
public class GeneticAlgorithmEngine {

    private final GAConfig config;

    private final Function<Random, Chromosome> creator; //mmebuat kromosom secara acak
    private final ToDoubleFunction<Chromosome> fitness; //menghitung nilai fitness kromosom
    private final Predicate<Chromosome> validator;      //memeriksa apakah kromosom sudah memenuhi syarat
    private final UnaryOperator<Chromosome> repair;     //memperbaiki kromosom yang tidak valid
    private final SelectionOperator selection;          //memilih individu untuk menjadi induk
    private final CrossoverOperator crossover;          //menggabungkan dua induk untuk menghasilkan anak
    private final MutationOperator mutation;            //mengubah gen secara acak

    private int generations;    //jumlah generasi yang sudah dibentuk
    private int evaluations;    //jumlah kromosom yang sudah dievaluasi
    private boolean solved;     //variabel untuk menandakan apakah solusi valid sudah ditemukan

    //constructor
    public GeneticAlgorithmEngine(GAConfig config, Function<Random, Chromosome> creator, ToDoubleFunction<Chromosome> fitness, Predicate<Chromosome> validator, UnaryOperator<Chromosome> repair, SelectionOperator selection, CrossoverOperator crossover, MutationOperator mutation) {
        this.config = config;
        this.creator = creator;
        this.fitness = fitness;
        this.validator = validator;
        this.repair = repair;
        this.selection = selection;
        this.crossover = crossover;
        this.mutation = mutation;
    }


    //menjalankan GA sampai menemukan solusi valid/batas generasi tercapai
    public Individual run() {
        //generator angka acak berdasarkan seed agar hasil bisa diulang
        Random random = new Random(config.seed());   

        //mengatur ulang sebelum GA dijalankan
        generations = 0;
        evaluations = 0;
        solved = false;

        //membuat populasi awal dengan jumlah sesuai konfigurasi
        List<Individual> population = new ArrayList<>();
        
        while (population.size() < config.populationSize()) {
            Individual individual = evaluate(creator.apply(random)); //membuat kromosom acak dan hitung fitnesnya
            if (solved){
                return individual; //mengembalikan individu jika solusi valid ditemukan
            }
            population.add(individual);
        }

        //mengurutkan individu berdasarkan fitness dari yang terbaik
        Collections.sort(population);


        //looping selama batas generasi belum tercapai
        while (generations < config.maxGenerations()) {
            // Elitisme: E individu terbaik disalin tanpa evaluasi ulang
            List<Individual> next = new ArrayList<>(population.subList(0, config.eliteCount()));
            generations++;

            //looping untuk mengiisi sisa populasi dnegan individu hasil reproduksi
            while (next.size() < config.populationSize()) {

                //memilih individu sebagai induk
                Chromosome a = selection.select(population, random).chromosome();
                Chromosome b = selection.select(population, random).chromosome();

                Chromosome[] children;

                if (random.nextDouble() < config.crossoverRate()) {
                    //melakukan crossover untuk menghasilkan anak
                    children = crossover.crossover(a, b, random);
                } else {
                    //jika tidak crossover, salin kedua induk sebagai anak
                    children = new Chromosome[] { a.copy(), b.copy() };
                }

                //looping untuk setiap anak yang dihasilkan
                for (Chromosome child : children) {

                    //menghentikan proses jika jumlah populasi sudah terpenuhi
                    if (next.size() == config.populationSize()){
                        break; 
                    }
                    //melakukan mutasi pada anak sesuai mutation rate
                    mutation.mutate(child, config.mutationRate(), random);
                    
                    //memperbaiki kromosom jika diperlukan dan menghitung fitness
                    Individual individual = evaluate(child);

                    if (solved){
                        return individual; //mengembalikan individu jika solusi valid ditemukan
                    }
                    next.add(individual);
                }
            }
            population = next; //menggunakan populasi baru untuk generasi berikutnya
            Collections.sort(population); //mengurutkan kembali individu berdasarkan fitness terbaik
        }
        return population.get(0); //mengembalikan individu dengan fitnes terbaik jika belum ditemukan
    }

    //memperbaiki kromosom, memeriksa validitas, dan menghitung fitness
    private Individual evaluate(Chromosome chromosome) {
        //memperbaiki kromosom sebelum dilakukan pemeriksaan dan penilaian
        Chromosome repaired = repair.apply(chromosome);

        evaluations++; //iterasi jumlah evaluasi yang sudah dilakukan
        solved = validator.test(repaired); //memeriksa apakah kromosom sudah memenuhi syarat solusi

        //menghitung fitness dan membungkus kromosom menjadi Individual
        return new Individual(repaired, fitness.applyAsDouble(repaired));
    }

    public int getGenerations(){ 
        return generations; 
    }
    public int getEvaluations(){ 
        return evaluations; 
    }
    public boolean isSolved(){ 
        return solved; 
    }
}
