package puzzle;

import chromosome.GridChromosome;

/**
 * Class ini bertugas untuk menampilkan papan dari angka menjadi simbol 
 */
public class PuzzleRenderer {
    public static void render(Puzzle puzzle){ // method untuk menampilkan puzzle awal
        System.out.println("Puzzle Awal:"); 
        printGrid(puzzle.getInitialGrid()); // mengambil papan awal dan menampilkannya
    }

    public static void render(GridChromosome chromosome){ // menampilkan chromosome
        System.out.println("Chromosome: ");
        printGrid(chromosome.getGenes()); // mengambil dan menampilkan gen
    }

    private static void printGrid(int[][] grid){ // method untuk menampilkan array 2d
        for (int row = 0; row < grid.length; row++) { // membaca setiap baris dan kolom papan
            for (int col = 0; col < grid.length; col++) {
                System.out.print(getSymbol(grid[row][col]) + " "); // mengubah angka menjadi simbol lalu ditampilkan
            }
            System.out.println();
        }
    }

    private static String getSymbol(int value){
        if(value == 0){ // memeriksa apakah nilai adalah 0 
            return "?"; // mengembalikan simbol cell yang belum diketahui
        } else if(value == 1){ // memeriksa apakah nilai adalah 1
            return "o"; // mengembalikan simbol circle
        } else if(value == 2){ // memeriksa apakah nilai adalah 2
            return "-"; // mengembalikan simbol stick horizontal
        } else if(value == 3){ // memeriksa apakah nilai adalah 3
            return "I"; // mengembalikan simbol stick vertikal
        } else{ // jika nilainya bukan 0-3
            return "x"; // mengembalikan simbol cell kosong
        } 
    }
}
