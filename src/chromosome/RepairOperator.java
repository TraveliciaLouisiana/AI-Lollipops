package chromosome;

import puzzle.LollipopRules;

//class untuk memperbaiki chromosome yang masih memiliki pelanggaran aturan 
public class RepairOperator {
    
    //private constructor agar tidak bisa membuat objek RepairOperator
    private RepairOperator(){} 

    //method untuk memperbaiki chromosome
    public static Chromosome repair(Chromosome chromosome){
        //memastikan chromosome tidak kosong 
        if(chromosome == null){
            throw new IllegalArgumentException("Chromosome tidak boleh null");
        }

        //memastikan chromosome menggunakan bentuk GridChromosome
        if(!(chromosome instanceof GridChromosome)){
            throw new IllegalArgumentException("Chromosome harus berupa GridChromosome");
        }

        //membuat salinan agar chromosome asli tidak langsung berubah 
        GridChromosome grid = (GridChromosome) chromosome.copy();

        //menghitung jumlah pelanggaran awal
        int pelanggaranAwal = LollipopRules.countFinalViolations(grid.getGenes());
        
        //mengulang perbaikan selama masih ada perubahan 
        boolean adaPerubahan = true;

        while(adaPerubahan) {
            //menandakan apakah ada cell yang berhasil diperbaiki
            adaPerubahan = false;

            //membaca setiap cell pada papan 
            for(int row=0; row < grid.getSize(); row++){
                for(int col=0; col < grid.getSize(); col++){

                    //cell petunjuk awal tidak boleh diubah 
                    if(grid.isFixed(row, col)){
                        continue; 
                    }

                    //menyimpan nilai awal cell
                    int nilaiAwal = grid.getGene(row, col);

                    //menyimpan jumlah pelanggaran terbaik 
                    int pelanggaranTerbaik = LollipopRules.countFinalViolations(grid.getGenes());

                    //menyimpan nilai terbaik yang ditemukan
                    int nilaiTerbaik = nilaiAwal;

                    //mencoba seluruh kemungkinan nilai cell
                    for(int nilai=0; nilai <= 3; nilai++){

                        //mencoba nilai baru pada cell
                        grid.setGene(row, col, nilai);

                        //menghitung pelanggaran setelah nilai diubah 
                        int pelanggaranBaru = LollipopRules.countFinalViolations(grid.getGenes());

                        //memilih nilai dengan jumlah pelanggaran lebih sedikit
                        if(pelanggaranBaru < pelanggaranTerbaik){
                            pelanggaranTerbaik = pelanggaranBaru;
                            nilaiTerbaik = nilai;
                        }
                    }

                    //menerapkan nilai terbaik jika lebih baik dari sebelumnya
                    if(pelanggaranTerbaik < LollipopRules.countFinalViolations(grid.getGenes())) {
                        grid.setGene(row, col, nilaiTerbaik);
                        //menandakan ada perubahan
                        adaPerubahan = true; 
                    }else {
                        //mengembalikan nilai awal jika tidak ada perbaikan 
                        grid.setGene(row, col, nilaiAwal);
                    }
                }
            }
        }
        //mengembalikan chromosome yang sudah diperbaiki
        return grid;
    }
}
