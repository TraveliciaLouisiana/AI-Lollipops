package operator.mutation;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import chromosome.*;
import operator.Cell;
/*
    GuidedMutation adalah mutasi yang memakai aturan permainan untuk memperbaiki cell yang melanggar.
    Sebagian mutasi tetap acak (random reset) agar GA tidak terjebak di local optimum,
    karena perbaikan ini melewati cell kosong dan lollipop yang sudah lengkap,
    serta tidak memeriksa aturan bagian sejenis dalam satu baris/kolom.

    Setiap cell di grid diperiksa dengan peluang pm. Cell yang terpilih akan di-reset acak (jika tidak fixed)
    atau diperbaiki berdasarkan jumlah pasangannya:
    CASE 1: belum punya pasangan → tambahkan pasangan di salah satu sisi yang kosong dan tidak fixed.
            Jika tidak ada: hapus cell ini (jika tidak fixed), atau ganti salah satu tetangga
            yang salah dengan pasangan yang benar (jika cell ini fixed)
    CASE 2: pasangan lebih dari satu → hapus salah satu pasangan yang tidak fixed
    CASE 3: pasangan tepat satu → jika ada tetangga lain yang menempel, hapus salah satunya (jika tidak fixed).
            Jika tidak ada, cell sudah benar dan dibiarkan

    GuidedMutation memiliki variasi sedang karena bisa menambah, menghapus, atau mengganti isi cell.
    Jika peluang random reset terlalu tinggi, perbaikan jarang terjadi dan hasilnya mendekati RandomMutation.

pseudocode
for each cell:
    draw a random number; if it is >= pm: skip this cell

    n% of the time:
        do a random reset on this cell (if it isn't fixed), then go to the next cell

    if the cell is empty: skip it

    partners = neighbours that complete a lollipop with this cell

    CASE 1: no partner → add one
        pick a random valid side that is empty and not fixed
        put the matching part there
        if there is no such side:
            if this cell isn't fixed: clear this cell
            if this cell is fixed: replace one wrong neighbour (not fixed) with the matching part

    CASE 2: more than one partner → remove one
        clear one random partner that isn't fixed

    CASE 3: exactly one partner → check for touching
        if any other neighbour is filled:
            clear one of those neighbours at random (if it isn't fixed)
        otherwise: it's correct, leave it alone
*/

public class GuidedMutation implements MutationOperator {

    //arah tetangga: atas, bawah, kiri, kanan (indeks 0-1 vertikal, 2-3 horizontal)
    private static final int[][] DIRS = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};

    private final double RANDOM_RESET_PROBABILITY; //peluang cell di-reset acak
    public GuidedMutation(double randomResetProbability) {
        if (randomResetProbability < 0 || randomResetProbability > 1) {
            throw new IllegalArgumentException("Random reset probability must be between 0 and 1.");
        }
        this.RANDOM_RESET_PROBABILITY = randomResetProbability;
    }

    @Override
    public void mutate(Chromosome child, double pm, Random random) {
        GridChromosome grid = (GridChromosome) child; //engine mengirim Chromosome, isinya GridChromosome (objek yang sama)
        
        //mendapatkan ukuran papan
        int size = grid.getSize();

        //loop untuk semua cell yang ada di genes tersebut
        for (int row = 0; row < size; row++) { //loop increment row
            for (int col = 0; col < size; col++) { //loop increment col
                
                if(random.nextDouble() < pm) { //skip cell kalo nga masuk peluangnya

                    //jika cell boleh diubah dan kena peluang random reset, maka reset acak (agar tidak stuk di local optimum)
                    if(!grid.isFixed(row, col) && random.nextDouble() < this.RANDOM_RESET_PROBABILITY){ 
                        RandomMutation.resetCell(grid, row, col, random); //reset acak ke nilai yang berbeda
                    } 

                    //peluang untuk cell tersebut diperbaiki
                    else {
                        repairCell(grid, row, col, random); //perbaiki cell sesuai case 1, 2, atau 3
                    }

                }
            }
        }
    }

    //memperbaiki satu cell berdasarkan jumlah pasangannya
    private static void repairCell(GridChromosome grid, int row, int col, Random random) {
        int cell = grid.getGene(row, col); //ambil nilai terbaru dari cell
        if (!Cell.isPart(cell)) { //cell kosong tidak perlu diperbaiki
            return;
        }

        List<Integer> partners = new ArrayList<>(); //arah yang sudah berisi pasangan
        List<Integer> options = new ArrayList<>();  //arah yang masih bisa diisi pasangan
        List<Integer> filled = new ArrayList<>();   //arah yang berisi bagian lain (bukan pasangan)

        for (int d = 0; d < DIRS.length; d++) { //cek keempat tetangga
            int r = row + DIRS[d][0]; //baris tetangga
            int c = col + DIRS[d][1]; //kolom tetangga
            if (r < 0 || r >= grid.getSize() || c < 0 || c >= grid.getSize()) { //lewati jika di luar papan
                continue;
            }

            int neighbour = grid.getGene(r, c);  //isi cell tetangga
            int needed = matchingPart(cell, d);  //bagian yang dibutuhkan di arah ini
            if (needed != Cell.EMPTY && neighbour == needed) { //tetangga melengkapi lollipop
                partners.add(d);
            } else if (Cell.isPart(neighbour)) { //tetangga berisi tapi bukan pasangan
                filled.add(d);
            } else if (needed != Cell.EMPTY && neighbour == Cell.EMPTY && !grid.isFixed(r, c)) { //tetangga kosong dan boleh diisi
                options.add(d);
            }
        }

        //case 1: belum punya pasangan
        if (partners.isEmpty()) { 

            //tidak ada sisi kosong dan cell ini boleh diubah, maka hapus cell ini
            if (options.isEmpty() && !grid.isFixed(row, col)) { 
                grid.setGene(row, col, Cell.EMPTY); //hapus cell ini
                return; //selesai, tidak perlu memasang pasangan
            }
            
            //tidak ada sisi kosong, tapi cell ini fixed (tidak boleh diubah), maka cari tetangga yang salah untuk diganti
            if (options.isEmpty()) { 
                for (int direction : filled) { //cek setiap tetangga yang berisi bagian salah
                    if (matchingPart(cell, direction) != Cell.EMPTY && !grid.isFixed(row + DIRS[direction][0], col + DIRS[direction][1])) { //arahnya cocok dan boleh diubah
                        options.add(direction); //maka tetangga ini boleh diganti
                    }
                }
            }
            
            //ada sisi yang bisa dipasangi
            if (!options.isEmpty()) { 
                int d = options.get(random.nextInt(options.size())); //pilih satu sisi secara acak
                grid.setGene(row + DIRS[d][0], col + DIRS[d][1], matchingPart(cell, d)); //pasang pasangannya
            }
        } 
        
        //case 2: pasangan lebih dari satu
        else if (partners.size() > 1) { 
            clearRandom(grid, row, col, partners, random); //hapus satu pasangan
        } 
        
        //case 3: pasangan tepat satu
        else { 
            clearRandom(grid, row, col, filled, random); //hapus satu tetangga lain yang menempel (jika ada)
        }
    }

    //bagian yang melengkapi lollipop di arah d, atau EMPTY kalau tidak ada
    private static int matchingPart(int cell, int direction) {
        boolean vertical = direction < 2; //arah atas/bawah
        if (cell == Cell.CIRCLE) { //circle butuh stick yang searah
            return vertical ? Cell.VERTICAL : Cell.HORIZONTAL;
        }
        if (cell == Cell.HORIZONTAL) { //stick horizontal butuh circle di kiri/kanan
            return vertical ? Cell.EMPTY : Cell.CIRCLE;
        }
        if (cell == Cell.VERTICAL) { //stick vertikal butuh circle di atas/bawah
            return vertical ? Cell.CIRCLE : Cell.EMPTY;
        }
        return Cell.EMPTY; //cell kosong tidak punya pasangan
    }

    //menghapus satu tetangga acak yang tidak fixed dari daftar arah
    private static void clearRandom(GridChromosome grid, int row, int col, List<Integer> dirs, Random random) {
        dirs.removeIf(d -> grid.isFixed(row + DIRS[d][0], col + DIRS[d][1])); //buang arah yang cell-nya fixed
        
        if (!dirs.isEmpty()) { //masih ada yang boleh dihapus
            int d = dirs.get(random.nextInt(dirs.size())); //pilih satu secara acak
            grid.setGene(row + DIRS[d][0], col + DIRS[d][1], Cell.EMPTY); //kosongkan cell tersebut
        }
    }
}
