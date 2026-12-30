package puzzle;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;

/**
 * Class ini bertugas untuk membaca file .txt dan mengubah simbol menjadi angka
 */

public class PuzzleReader {
    public static Puzzle read(String fileName){ // membuat method untuk membaca file dan menghasilkan objek Puzzle
        try{ // memulai try untuk mencoba membaca file
            Scanner input = new Scanner(new File(fileName)); // membuka file 
            int size = input.nextInt(); //membaca angka pertama sebagai ukuran papan
            int[][] grid = new int[size][size]; // membuat array 2d sesuai ukuran papan

            for (int row = 0; row < size; row++) { // membaca papan
                for (int col = 0; col < size; col++) {
                    String symbol = input.next(); // membaca satu simbol dari file input

                    // setiap simbol diubah menjadi angka 
                    if(symbol.equals("?")){ // memeriksa apakah simbol merupakan cell yang belum diketahui
                        grid[row][col] = 0; // menyimpan angka 0 untuk cell yang belum diketahui
                    } else if(symbol.equals("o")){ // memeriksa apakah simbol merupakan circle
                        grid[row][col] = 1; // menyimpan angka 1 untuk circle
                    } else if(symbol.equals("-")){ // memeriksa apakah simbol merupakan stick horizontal
                        grid[row][col] = 2; // menyimpan angka 2 untuk stick horizontal
                    } else if(symbol.equals("I")){ // memeriksa apakah simbol merupakan stick vertikal
                        grid[row][col] = 3; // menyimpan angka 3 untuk stick vertikal
                    } else if(symbol.equals("x")){ // memeriksa apakah simbol merupakan cell kosong
                        grid[row][col] = 4; // menyimpan angka 4 untuk cell kosong
                    } else{
                        System.out.println("Simbol tidak dikenal: " + symbol); // menangani simbol yang tidak dikenali
                        input.close();
                        return null;
                    }
                }
            }

            input.close(); // menutup file setelah seluruh data dibaca
            return new Puzzle(size, grid); // membuat dan mengembalikan objek Puzzle dari data yang sudah dibaca

        } catch(FileNotFoundException e){ // menangani kondisi ketika file tidak ditemukan
            System.out.println("File puzzle tidak ditemukan: " + fileName); // menampilkan pesan kesalahan
            return null; // mengembalikan null karena objek puzzle tidak berhasil dibuat
        }
    }
}
