package puzzle;

/**
 * Class ini bertugas untuk memeriksa aturan permainan dan menghitung jumlah pelanggaran pada papan.
 * Aturan 1: satu lollipop adalah satu circle dan satu stick yang bersebelahan dengan arah yang sesuai (matchingPart).
 * Aturan 2: setiap circle dan stick harus menjadi bagian dari tepat satu lollipop (hasWrongPair).
 * Aturan 3: lollipop yang berbeda tidak boleh bersentuhan sisi, tetapi diagonal boleh (isTouchingOther).
 * Aturan 4: dua bagian sejenis dalam satu baris/kolom harus dipisahkan bagian yang berbeda jenis (hasSameTypeNext).
 *
 * Setiap cell yang berisi menambah 1 untuk setiap pemeriksaan yang dilanggar. Nilai 0 berarti tidak ada pelanggaran.
 * Contoh: dua baris "o -" yang bertumpuk menghasilkan 6, yaitu 4 dari aturan 3 dan 2 dari aturan 4.
 */
public class LollipopRules {
    // arah tetangga: atas, bawah, kiri, kanan (indeks 0-1 vertikal, 2-3 horizontal)
    public static final int[][] DIRS = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};

    // menghitung pelanggaran pada papan yang belum selesai: ? berarti belum diketahui
    public static int countViolations(int[][] grid) {
        int total = 0; // jumlah seluruh pelanggaran
        for (int row = 0; row < grid.length; row++) { // membaca baris dan kolom papan
            for (int col = 0; col < grid.length; col++) {
                if (!Cell.isPart(grid[row][col])) {
                    continue; // cell kosong tidak punya aturan
                }
                if (hasWrongPair(grid, row, col)) {
                    total++; // melanggar aturan 2
                }
                if (isTouchingOther(grid, row, col)) {
                    total++; // melanggar aturan 3
                }
                if (hasSameTypeNext(grid, row, col, 0, 1)) {
                    total++; // melanggar aturan 4 ke arah kanan
                }
                if (hasSameTypeNext(grid, row, col, 1, 0)) {
                    total++; // melanggar aturan 4 ke arah bawah
                }
            }
        }
        return total; // mengembalikan jumlah pelanggaran
    }

    // menghitung pelanggaran pada kandidat GA: cell bernilai 0 dianggap kosong
    public static int countFinalViolations(int[][] grid) {

        int[][] closed = new int[grid.length][grid.length]; // salinan agar papan asli tidak berubah
        
        for (int row = 0; row < grid.length; row++) { // membaca baris dan kolom papan
            for (int col = 0; col < grid.length; col++) {
                if (grid[row][col] == Cell.EMPTY) {
                    closed[row][col] = Cell.PROVEN_EMPTY; // tebakan kosong dianggap pasti kosong
                } else {
                    closed[row][col] = grid[row][col]; // isi lainnya disalin apa adanya
                }
            }
        }
        return countViolations(closed); // menghitung dengan aturan yang sama
    }

    // aturan 2: true jika cell tidak mungkin punya tepat satu pasangan
    private static boolean hasWrongPair(int[][] grid, int row, int col) {

        int mates = 0; // jumlah tetangga yang melengkapi lollipop
        boolean open = false; // true jika masih ada sisi ? yang bisa diisi pasangan

        for (int direction = 0; direction < DIRS.length; direction++) { // memeriksa keempat tetangga

            int rowNeighbour = row + DIRS[direction][0]; // baris tetangga
            int colNeighbour = col + DIRS[direction][1]; // kolom tetangga
            int needed = matchingPart(grid[row][col], direction); // bagian yang dibutuhkan di arah ini

            if (!isInside(grid.length, rowNeighbour, colNeighbour) || needed == Cell.EMPTY) {
                continue; // di luar papan atau arah ini tidak bisa berisi pasangan
            }

            if (grid[rowNeighbour][colNeighbour] == needed) {
                mates++; // pasangan ditemukan
            } 
            
            else if (grid[rowNeighbour][colNeighbour] == Cell.EMPTY) {
                open = true; // pasangan masih mungkin ditambahkan
            }
        }

        return mates > 1 || (mates == 0 && !open); // pasangan berlebih, atau tidak mungkin punya pasangan
    }

    // aturan 3: true jika ada tetangga berisi yang bukan pasangan
    private static boolean isTouchingOther(int[][] grid, int row, int col) {

        for (int d = 0; d < DIRS.length; d++) { // memeriksa keempat tetangga

            int rowNeighbour = row + DIRS[d][0]; // baris tetangga
            int colNeighbour = col + DIRS[d][1]; // kolom tetangga

            if (!isInside(grid.length, rowNeighbour, colNeighbour) || !Cell.isPart(grid[rowNeighbour][colNeighbour])) {
                continue; // di luar papan atau kosong, jadi tidak menempel
            }
            if (grid[rowNeighbour][colNeighbour] != matchingPart(grid[row][col], d)) {
                return true; // tetangga berisi, tetapi bukan pasangan
            }
        }
        return false; // semua tetangga kosong atau merupakan pasangan
    }

    // aturan 4: true jika bagian berikutnya di arah (dr, dc) sejenis dan hanya dipisahkan cell kosong
    private static boolean hasSameTypeNext(int[][] grid, int row, int col, int dr, int dc) {
        int r = row + dr; // mulai dari cell berikutnya
        int c = col + dc;
        while (isInside(grid.length, r, c) && grid[r][c] == Cell.PROVEN_EMPTY) {
            r += dr; // cell kosong tidak memisahkan, jadi dilewati
            c += dc;
        }
        // berhenti di ? tidak melanggar karena cell itu masih bisa diisi pemisah
        return isInside(grid.length, r, c) && grid[r][c] == grid[row][col];
    }

    // aturan 1: bagian yang melengkapi lollipop di arah d, atau EMPTY jika tidak ada
    public static int matchingPart(int cell, int d) {

        boolean vertical = d < 2; // indeks 0-1 adalah arah atas/bawah

        if (cell == Cell.CIRCLE) {
            return vertical ? Cell.VERTICAL : Cell.HORIZONTAL; // circle butuh stick yang searah
        }
        if (cell == Cell.HORIZONTAL) {
            return vertical ? Cell.EMPTY : Cell.CIRCLE; // stick horizontal butuh circle di kiri/kanan
        }
        if (cell == Cell.VERTICAL) {
            return vertical ? Cell.CIRCLE : Cell.EMPTY; // stick vertikal butuh circle di atas/bawah
        }
        return Cell.EMPTY; // cell kosong tidak punya pasangan
    }

    // true jika posisi berada di dalam papan
    public static boolean isInside(int size, int r, int c) {
        return r >= 0 && r < size && c >= 0 && c < size;
    }
}
