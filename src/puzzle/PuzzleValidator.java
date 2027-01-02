package puzzle;

import chromosome.Chromosome;
import chromosome.GridChromosome;

//class ini bertugas untuk memeriksa apakah chromosome sudah menjadi solusi puzzle yang valid
public class PuzzleValidator {

    //method untuk memeriksa apakah susunan puzzle sudah memenuhi semua aturan
    public static boolean isValid(Chromosome chromosome){

        //memastikan chromosome yang diperiksa menggunakan Grid Chromosome
        if(!(chromosome instanceof GridChromosome)){
            //jika bukan GridChromosome, maka dianggap tidak valid
            return false; 
        }

        //mengubah chromosome menjadi GridChromosome agar isi papan bisa diperiksa
        GridChromosome grid = (GridChromosome) chromosome;

        //memeriksa apakah struktur chromosome sudah benar
        if(!grid.isValidStructure()){
            //jika struktur salah, maka solusi tidak valid
            return false;
        }

        //mengambil isi papan dalam bentuk array 2 dimensi 
        int[][] genes = grid.getGenes();

        //menghitung jumlah pelanggaran aturan pada papan
        int pelanggaran = LollipopRules.countFinalViolations(genes);

        //solusi valid jika tidak memiliki pelanggaran aturan
        return pelanggaran == 0;
    }
}