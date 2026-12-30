package puzzle;

/**
 * Class ini bertugas untuk menyimpan informasi puzzle, yaitu ukuran papan, isi papan, dan posisi petunjuk awal.
 * Simbol `o`, `I`, dan `-` merupakan petunjuk awal yang sudah diberikan pada puzzle. Class `Puzzle` akan menyimpan posisi simbol-simbol tersebut agar tidak berubah selama proses GA.
 * Simbol `?` menunjukkan cell yang belum diketahui atau belum ditentukan isinya. Cell ini tidak ditandai sebagai cell tetap sehingga nantinya dapat diubah atau diisi oleh GA.
 * Simbol `x` menunjukkan cell yang pasti kosong dan tidak dapat digunakan untuk membentuk lollipop. Posisi cell `x` ditandai sebagai cell tetap sehingga tidak boleh diubah oleh GA.
**/

public class Puzzle {
    private int size; // menyimpan ukuran papan
    private int[][] initialGrid; // menyimpan isi awal papan
    private boolean[][] fixedCells; // menandai cell yang merupakan petunjuk awal 

    // constructor untuk membuat objek Puzzle
    public Puzzle(int size, int[][] initialGrid){
        this.size = size; // menyimpan ukuran papan ke atribut size
        this.initialGrid = new int[size][size]; // membuat array untuk menyimpan isi awal papan
        this.fixedCells = new boolean[size][size]; // membuat array untuk menandai petunjuk awal

        // membaca papan 
        for(int row = 0; row < size; row++){
            for(int col = 0; col < size; col++){
                this.initialGrid[row][col] = initialGrid[row][col]; // menyalin isi cell ke papan milik objek saat ini

                // memeriksa apakah semua simbol selain ? merupakan cell tetap
                if(initialGrid[row][col] != 0){
                    this.fixedCells[row][col] = true; // untuk menendai cell tersebut sebagai petunjuk awal
                } else{
                    this.fixedCells[row][col] = false; 
                }
            }
        }
    } 

    // getter untuk mendapatkan ukuran papan
    public int getSize(){
        return size;
    }

    // getter untuk mendapatkan isi cell tertentu 
    public int getCell(int row, int col){
        return initialGrid[row][col];
    }

    // method untuk memeriksa apakah cell merupakan petunjuk awal
    public boolean isFixed(int row, int col){
        return fixedCells[row][col]; 
    }

    // method untuk mendapatkan salinan papan awal
    public int[][] getInitialGrid(){
        int[][] copy = new int[size][size]; // membuat array baru untuk menampung salinan papan
        for(int row = 0; row < size; row++){ // membaca papan
            for (int col = 0; col < size; col++) {
                copy[row][col] = initialGrid[row][col]; // menyalin ke array baru
            }
        }
        return copy; // return salinan papan
    }

    //method untuk menghitung jumlah cell yang sudah tetap
    public int countFixedCells(){
        int total = 0; // variabel untuk menghitung jumlah cell
        for (int row = 0; row < size; row++) { 
            for (int col = 0; col < size; col++) {
                if(fixedCells[row][col]){ // memeriksa apakah cell merupakan cell tetap
                    total++; // menambah jumlah cell tetap 
                }
            }
        }
        return total; // return jumlah cell tetap
    }
}
