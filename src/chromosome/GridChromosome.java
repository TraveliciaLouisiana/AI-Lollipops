package chromosome;

import java.util.Random;

import puzzle.Puzzle;

public class GridChromosome implements Chromosome {
    private Puzzle puzzle; // menyimpan referensi puzzle yang menjadi dasar chromosome
    private int[][] genes; // menyimpan gen dalam bentuk array 2d;
    private boolean[][] fixedCells; // menyimpan informasi cell yang tidak boleh diubah

    // constructor untuk membuat chromosome
    public GridChromosome(Puzzle puzzle) {
        this.puzzle = puzzle; // menyimpan objek puzzle yang digunakan
        int size = puzzle.getSize(); // mengambil ukuran papan
        genes = new int[size][size]; // membuat array gen sesuai uk. papan
        fixedCells = new boolean[size][size]; // membuat array untuk menandai gen yang tetap

        for (int row = 0; row < size; row++) { // membaca baris dan kolom papan
            for (int col = 0; col < size; col++) {
                genes[row][col] = puzzle.getCell(row, col); // menyalin nilai cell awal ke chromosome
                fixedCells[row][col] = puzzle.isFixed(row, col); // menyalin informasi petunjuk awal dari puzzle
            }
        }
    }

    // constructor untuk menyalin chromosome
    private GridChromosome(GridChromosome source) {
        this.puzzle = source.puzzle; // menggunakan puzzle yang sama dengan chromosome sumber
        int size = source.genes.length; // mengambil ukuran chromosome
        genes = new int[size][size]; // membuat array baru untuk menyalin gen
        fixedCells = new boolean[size][size]; // membuat array untuk menandai gen yang tetap

        for (int row = 0; row < size; row++) { // membaca baris dan kolom papan
            for (int col = 0; col < size; col++) {
                genes[row][col] = source.genes[row][col]; // menyalin nilai gen dari chromosome sumber
                fixedCells[row][col] = source.fixedCells[row][col]; // menyalin status tetap setiap cell
            }
        }
    }

    public int getSize() { // mengambil ukuran papan
        return genes.length; // mengembalikan jumlah baris chromosome
    }

    public int getGene(int row, int col) { // method untuk mengambil nilai gen pada posisi tertentu
        return genes[row][col]; // mengembalikan nilai gen
    }

    public void setGene(int row, int col, int value) { // method untuk mengubah nilai gen
        if (fixedCells[row][col] == false && value >= 0 && value <= 3) { // memastikan cell boleh diubah dan nilainya
                                                                         // valid
            genes[row][col] = value; // mengubah nilai gen
        }
    }

    public boolean isFixed(int row, int col) { // method untuk memeriksa apakah gen merupakan petunjuk awal
        return fixedCells[row][col]; // mengembalikan status tetap atau tidaknya cell
    }

    public int[][] getGenes() { // mengambil isi seluruh gen
        int[][] copy = new int[getSize()][getSize()];

        for (int row = 0; row < getSize(); row++) {
            for (int col = 0; col < getSize(); col++) {
                copy[row][col] = genes[row][col];
            }
        }

        return copy; // mengembalikan hasil copy gen
    }

    public void randomizeEmptyCells(Random random) { // method untuk mengisi cell yang belum tetap dengan nilai acak
        for (int row = 0; row < getSize(); row++) { // membaca baris dan kolom papan
            for (int col = 0; col < getSize(); col++) {
                if (fixedCells[row][col] == false) { // memeriksa apakah cell bukan petunjuk awal
                    genes[row][col] = random.nextInt(4); // menghasilkan angka acak dari 0 - 3
                }
            }
        }
    }

    public boolean isValidStructure() { // method untuk memeriksa struktur chromosome
        for (int row = 0; row < getSize(); row++) { // membaca baris dan kolom papan
            for (int col = 0; col < getSize(); col++) {
                // cell tetap harus sama dengan puzzle awal
                if (fixedCells[row][col]) {
                    if (genes[row][col] != puzzle.getCell(row, col)) {
                        return false;
                    }
                } else {
                    // cell yang dapat diubah hanya boleh bernilai o sampai 3
                    if (genes[row][col] < 0 || genes[row][col] > 3) {
                        return false;
                    }
                }
            }
        }
        return true; // mengembalikan true jika struktur chromosome sesuai
    }

    @Override
    public GridChromosome copy() { // membuat salinan chromosome untuk kebutuhan GA-engine
        return new GridChromosome(this); // mengembalikan chromosome baru hasil copy saat ini
    }
}
