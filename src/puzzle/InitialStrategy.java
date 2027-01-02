package puzzle;

import static puzzle.LollipopRules.DIRS;
import static puzzle.LollipopRules.isInside;
import static puzzle.LollipopRules.matchingPart;

import java.util.ArrayList;
import java.util.List;

/**
 * Class ini bertugas untuk mengisi cell yang sudah pasti sebelum GA dijalankan, mengikuti dokumen "Strategi Permainan".
 * Strategi dicoba berurutan. Setiap kali ada yang berhasil, pencarian diulang dari strategi pertama
 * sampai tidak ada lagi yang bisa disimpulkan. Tidak ada tebakan, jadi sisanya diserahkan kepada GA.
 *
 * Cara memakai: buat Puzzle baru dengan InitialStrategy.apply(puzzle), lalu gunakan Puzzle itu untuk GridChromosome.
 * Cell yang sudah disimpulkan menjadi fixed, jadi GA hanya mencari isi cell yang masih ?.
 *
 * Arah d pada kode mengikuti LollipopRules.DIRS: 0 atas, 1 bawah, 2 kiri, 3 kanan.
 * Pada contoh, ? berarti belum diketahui, x pasti kosong, dan titik berarti isinya tidak berpengaruh.
 *
 * Nomor strategi:
 * 0 ujung stick tertutup, 1 sisi stick, 2 lollipop lengkap, 3 circle dengan satu calon, 4 opsi membentuk sudut,
 * 5 cell tanpa calon pasangan, 6 pola dua part sejenis, 7 orientasi kuda, 8 hourglass, 9 neighbour,
 * 10 part yang berhadapan, 11 batas maksimum per baris atau kolom,
 * 12 dua stick menunjuk cell yang sama (tambahan, tidak ada di dokumen).
 */
public class InitialStrategy {
    public static final int COUNT = 13; // banyaknya strategi

    // satu langkah: strategi yang dipakai, cell yang diisi, dan papan sesudahnya
    public record Step(int strategy, List<Integer> cells, int[][] grid) {
    }

    private final int[][] grid; // papan yang sedang dikerjakan
    private final int size; // ukuran papan
    private List<Integer> filled = new ArrayList<>(); // cell yang diisi pada langkah ini

    // constructor private karena objek hanya dibuat lewat solve
    private InitialStrategy(int[][] source) {
        size = source.length; // menyimpan ukuran papan
        grid = copy(source); // papan asli tidak diubah
    }

    // menjalankan semua strategi dan mengembalikan Puzzle baru yang siap dipakai GA
    public static Puzzle apply(Puzzle puzzle) {
        List<Step> steps = solve(puzzle.getInitialGrid()); // getInitialGrid sudah berupa salinan
        if (steps.isEmpty()) { // memeriksa apakah ada strategi yang berhasil
            return puzzle; // tidak ada yang bisa disimpulkan, jadi puzzle tetap sama
        }
        return new Puzzle(puzzle.getSize(), steps.get(steps.size() - 1).grid()); // semua cell selain ? otomatis menjadi fixed
    }

    // menjalankan semua strategi dan mengembalikan langkah-langkahnya
    public static List<Step> solve(int[][] source) {
        InitialStrategy work = new InitialStrategy(source); // objek kerja dengan salinan papan
        List<Step> steps = new ArrayList<>(); // semua langkah yang berhasil, urut dari yang pertama
        int strategy = 0; // nomor strategi yang sedang dicoba
        while (strategy < COUNT) { // berhenti jika semua strategi gagal berturut-turut
            work.filled = new ArrayList<>(); // daftar cell dikosongkan untuk langkah baru
            work.applyStrategy(strategy); // mencoba strategi ini pada seluruh papan
            if (work.filled.isEmpty()) { // memeriksa apakah ada cell yang terisi
                strategy++; // tidak ada hasil, lanjut ke strategi berikutnya
            } else {
                steps.add(new Step(strategy, work.filled, copy(work.grid))); // menyimpan hasilnya; papan disalin agar tidak ikut berubah nanti
                strategy = 0; // papan berubah, jadi diperiksa ulang dari awal
            }
        }
        return steps; // mengembalikan semua langkah
    }

    // menjalankan satu strategi pada seluruh papan
    private void applyStrategy(int strategy) {
        if (strategy == 6) { // strategi per baris dan kolom
            forEachLine(this::sameTypePattern); // menjalankan strategi 6 di setiap baris dan kolom
            return; // strategi 6 tidak diperiksa per cell
        }
        if (strategy == 11) { // strategi 11 juga per baris dan kolom
            forEachLine(this::lineLimit); // menjalankan strategi 11 di setiap baris dan kolom
            return; // strategi 11 tidak diperiksa per cell
        }
        for (int row = 0; row < size; row++) { // strategi per cell
            for (int col = 0; col < size; col++) { // membaca setiap cell pada baris ini
                int cell = grid[row][col]; // isi cell yang sedang diperiksa
                boolean stick = cell == Cell.HORIZONTAL || cell == Cell.VERTICAL; // true jika cell berisi stick
                if (strategy == 0 && stick) { // strategi 0 dimulai dari stick
                    blockedEnd(row, col);
                } else if (strategy == 1 && stick) { // strategi 1 dimulai dari stick
                    stickSides(row, col);
                } else if (strategy == 2 && cell == Cell.CIRCLE) { // strategi 2 dimulai dari circle
                    finishedLollipop(row, col);
                } else if (strategy == 3 && cell == Cell.CIRCLE) { // strategi 3 dimulai dari circle
                    singleOption(row, col);
                } else if (strategy == 4 && cell == Cell.CIRCLE) { // strategi 4 dimulai dari circle
                    cornerOptions(row, col);
                } else if (strategy == 5 && cell == Cell.EMPTY) { // strategi 5 memeriksa cell ?
                    noPartner(row, col);
                } else if (strategy == 7 && stick) { // strategi 7 dimulai dari stick
                    knight(row, col);
                } else if (strategy == 8 && cell == Cell.CIRCLE) { // strategi 8 dimulai dari circle
                    hourglass(row, col);
                } else if (strategy == 9 && cell == Cell.EMPTY) { // strategi 9 memeriksa cell ?
                    neighbour(row, col);
                } else if (strategy == 10 && Cell.isPart(cell)) { // strategi 10 dimulai dari circle atau stick
                    facing(row, col);
                } else if (strategy == 12 && cell == Cell.EMPTY) { // strategi 12 memeriksa cell ?
                    twoSticks(row, col);
                }
            }
        }
    }

    // 0: satu ujung stick di luar papan atau x, jadi circle pasti di ujung lainnya
    // contoh: x - ?  menjadi  x - o
    // alasan: setiap stick wajib punya satu circle, dan hanya ujung ini yang masih bisa diisi
    private void blockedEnd(int row, int col) {
        if (mateOf(row, col) >= 0) { // memeriksa apakah stick sudah berpasangan
            return; // stick sudah punya circle
        }
        for (int d = 0; d < 4; d++) { // memeriksa keempat arah
            int opposite = d ^ 1; // pasangan arah: atas-bawah dan kiri-kanan
            if (matchingPart(grid[row][col], d) == Cell.CIRCLE && isClosed(row + DIRS[d][0], col + DIRS[d][1])) { // ujung stick yang tertutup
                fill(row + DIRS[opposite][0], col + DIRS[opposite][1], Cell.CIRCLE); // circle diisi di ujung lainnya
            }
        }
    }

    // 1: kedua sisi panjang stick pasti kosong
    // contoh: cell di atas dan di bawah stick - menjadi x; untuk stick I, cell di kiri dan kanannya
    // alasan: circle hanya boleh menempel di ujung stick, dan part lain tidak boleh bersentuhan
    private void stickSides(int row, int col) {
        for (int d = 0; d < 4; d++) { // memeriksa keempat arah
            if (matchingPart(grid[row][col], d) == Cell.EMPTY) { // arah ini bukan ujung stick
                fill(row + DIRS[d][0], col + DIRS[d][1], Cell.PROVEN_EMPTY); // sisi panjang stick diisi x
            }
        }
    }

    // 2: semua tetangga lollipop yang lengkap pasti kosong, termasuk tiga sisi lain circle
    // contoh: . ? ? .           . x x .
    //         ? o - ?  menjadi  x o - x
    //         . ? ? .           . x x .
    // alasan: part dari lollipop yang berbeda tidak boleh bersentuhan sisi
    private void finishedLollipop(int row, int col) {
        int mate = mateOf(row, col); // arah stick dari circle ini
        if (mate < 0) {
            return; // lollipop belum lengkap
        }
        for (int[] dir : DIRS) { // memeriksa keempat arah dari circle dan stick
            fill(row + dir[0], col + dir[1], Cell.PROVEN_EMPTY); // tetangga circle
            fill(row + DIRS[mate][0] + dir[0], col + DIRS[mate][1] + dir[1], Cell.PROVEN_EMPTY); // tetangga stick
        }
    }

    // 3: circle yang hanya punya satu sisi terbuka langsung dipasangkan
    // contoh: x o ? dengan atas dan bawah circle tertutup, menjadi x o -
    // alasan: setiap circle wajib punya satu stick, dan hanya sisi ini yang masih bisa diisi
    private void singleOption(int row, int col) {
        List<Integer> options = options(row, col); // arah yang masih bisa diisi stick
        if (options.size() == 1) { // hanya tersisa satu kemungkinan
            int d = options.get(0); // satu-satunya arah yang terbuka
            fill(row + DIRS[d][0], col + DIRS[d][1], matchingPart(Cell.CIRCLE, d)); // stick diisi sesuai arahnya
        }
    }

    // 4: dua sisi terbuka yang membentuk sudut membuat cell diagonal di antaranya kosong
    // contoh: circle hanya bisa diisi di kanan atau bawah
    //         o ?           o ?
    //         ? ?  menjadi  ? x
    // alasan: di sisi mana pun stick nanti berada, cell diagonal itu menempel pada sisi panjangnya
    private void cornerOptions(int row, int col) {
        List<Integer> options = options(row, col); // arah yang masih bisa diisi stick
        if (options.size() == 2 && options.get(0) < 2 && options.get(1) >= 2) { // satu arah vertikal dan satu horizontal
            fill(row + DIRS[options.get(0)][0], col + DIRS[options.get(1)][1], Cell.PROVEN_EMPTY); // cell diagonal di antara kedua arah
        }
    }

    // 5: cell yang semua tetangganya x tidak bisa menjadi lollipop
    // alasan: circle butuh stick di sebelahnya dan stick butuh circle di sebelahnya, tetapi keduanya tidak mungkin ada
    private void noPartner(int row, int col) {
        for (int[] dir : DIRS) { // memeriksa keempat tetangga
            if (!isClosed(row + dir[0], col + dir[1])) { // tetangga ini ada di papan dan bukan x
                return; // masih ada tetangga yang mungkin menjadi pasangan
            }
        }
        fill(row, col, Cell.PROVEN_EMPTY); // semua tetangga tertutup, jadi cell ini kosong
    }

    // 7: circle dan stick berposisi seperti langkah kuda, jadi cell sudutnya (ujung stick) tidak bisa circle
    // contoh: - ?           - x
    //         . ?  menjadi  . ?
    //         . o           . o
    // alasan: jika cell sudut berisi circle, stick - menjadi pasangannya, sehingga cell di bawahnya harus kosong.
    // Akibatnya dua circle berurutan di satu kolom tanpa pemisah, padahal itu dilarang.
    private void knight(int row, int col) {
        for (int d = 0; d < 4; d++) { // memeriksa keempat arah dari stick
            if (matchingPart(grid[row][col], d) != Cell.CIRCLE) {
                continue; // hanya ujung stick
            }
            int jointRow = row + DIRS[d][0]; // baris cell sudut, yaitu cell di ujung stick
            int jointCol = col + DIRS[d][1]; // kolom cell sudut
            for (int side = 0; side < 4; side++) { // mencari circle dari cell sudut
                boolean turns = side / 2 != d / 2; // harus tegak lurus dengan stick; d / 2 adalah 0 untuk vertikal, 1 untuk horizontal
                if (turns && valueAt(jointRow + 2 * DIRS[side][0], jointCol + 2 * DIRS[side][1]) == Cell.CIRCLE
                        && !Cell.isPart(valueAt(jointRow + DIRS[side][0], jointCol + DIRS[side][1]))) {
                    fill(jointRow, jointCol, Cell.PROVEN_EMPTY); // cell sudut tidak bisa circle, jadi kosong
                }
            }
        }
    }

    // 8: dua circle yang bersentuhan diagonal membuat dua cell bersama dan dua cell diagonal luarnya kosong
    // contoh: ? ? . .           x ? . .
    //         ? o ? .  menjadi  ? o x .
    //         . ? o ?           . x o ?
    //         . . ? ?           . . ? x
    // alasan: part apa pun di cell bersama akan menempel pada dua circle, padahal paling banyak hanya boleh satu
    private void hourglass(int row, int col) {
        for (int side = -1; side <= 1; side += 2) { // circle kedua di kiri bawah atau kanan bawah
            if (valueAt(row + 1, col + side) == Cell.CIRCLE) { // kedua circle bersentuhan diagonal
                fill(row, col + side, Cell.PROVEN_EMPTY); // cell yang menempel pada kedua circle
                fill(row + 1, col, Cell.PROVEN_EMPTY); // cell bersama yang kedua
                fill(row - 1, col - side, Cell.PROVEN_EMPTY); // cell luar, turunan dari strategi 4
                fill(row + 2, col + 2 * side, Cell.PROVEN_EMPTY); // cell luar di dekat circle kedua
            }
        }
    }

    // 9: cell yang menempel pada circle sekaligus ditunjuk ujung stick pasti kosong
    // contoh: - ? o  menjadi  - x o
    // alasan: ujung stick hanya boleh berisi circle atau kosong, sedangkan circle di sini akan menempel pada circle lain
    private void neighbour(int row, int col) {
        boolean circle = false; // true jika menempel pada circle
        boolean pointed = false; // true jika ada stick yang mengarah ke cell ini
        for (int d = 0; d < 4; d++) { // memeriksa keempat tetangga
            int value = valueAt(row + DIRS[d][0], col + DIRS[d][1]); // isi tetangga di arah d
            circle |= value == Cell.CIRCLE; // tetap true jika sudah pernah menemukan circle
            pointed |= value == matchingPart(Cell.CIRCLE, d); // stick yang searah dengan arah tetangganya
        }
        if (circle && pointed) { // kedua syarat harus terpenuhi
            fill(row, col, Cell.PROVEN_EMPTY); // cell ini pasti kosong
        }
    }

    // 10: calon pasangan dicoret jika akan berhadapan dengan part sejenis dan hanya dipisahkan x
    // contoh: o ? x -  menjadi  o x x -
    // alasan: stick - di cell ? akan berurutan dengan stick - di kanan, karena x tidak dihitung sebagai pemisah
    private void facing(int row, int col) {
        if (mateOf(row, col) >= 0) { // memeriksa apakah part sudah berpasangan
            return; // lollipop sudah lengkap
        }
        for (int d = 0; d < 4; d++) { // memeriksa keempat arah calon pasangan
            int mate = matchingPart(grid[row][col], d); // jenis pasangan yang dibutuhkan di arah ini
            int r = row + DIRS[d][0]; // baris calon pasangan
            int c = col + DIRS[d][1]; // kolom calon pasangan
            if (mate == Cell.EMPTY || valueAt(r, c) != Cell.EMPTY) { // arahnya salah atau cell sudah diketahui
                continue; // bukan calon pasangan
            }
            for (int[] dir : DIRS) { // melihat ke empat arah dari posisi calon
                int nextRow = r + dir[0]; // baris cell berikutnya dari posisi calon
                int nextCol = c + dir[1]; // kolom cell berikutnya
                while (valueAt(nextRow, nextCol) == Cell.PROVEN_EMPTY) { // cell x tidak memisahkan, jadi dilewati
                    nextRow += dir[0]; // maju satu baris sesuai arah
                    nextCol += dir[1]; // maju satu kolom sesuai arah
                }
                if (valueAt(nextRow, nextCol) == mate) { // part yang ditemukan sejenis dengan calon
                    fill(r, c, Cell.PROVEN_EMPTY); // tetangga part hanya boleh pasangannya atau kosong
                }
            }
        }
    }

    // 12: cell yang ditunjuk stick vertikal dan horizontal sekaligus pasti kosong, karena circle di sana menempel pada keduanya
    // contoh: . I           . I
    //         - ?  menjadi  - x
    private void twoSticks(int row, int col) {
        boolean vertical = valueAt(row - 1, col) == Cell.VERTICAL || valueAt(row + 1, col) == Cell.VERTICAL; // dari atas atau bawah
        boolean horizontal = valueAt(row, col - 1) == Cell.HORIZONTAL || valueAt(row, col + 1) == Cell.HORIZONTAL; // dari kiri atau kanan
        if (vertical && horizontal) { // ditunjuk oleh kedua jenis stick
            fill(row, col, Cell.PROVEN_EMPTY); // cell ini pasti kosong
        }
    }

    // 6: tabel pola dua part sejenis dengan jarak 2 atau 3; cell yang sama di semua pola yang tersisa pasti benar
    // contoh: I ? ? ? I  menjadi  I x o x I, karena hanya ada satu pola yang mungkin
    // contoh: o x ? o    menjadi  o x - o, karena pola yang mengisi cell x sudah gugur
    // (row, col) adalah awal baris atau kolom; (dr, dc) bernilai (0, 1) untuk baris dan (1, 0) untuk kolom
    private void sameTypePattern(int row, int col, int dr, int dc) {
        int along = dc == 1 ? Cell.HORIZONTAL : Cell.VERTICAL; // stick yang sejajar dengan baris atau kolom
        int across = dc == 1 ? Cell.VERTICAL : Cell.HORIZONTAL; // stick yang tegak lurus
        int x = Cell.PROVEN_EMPTY; // singkatan agar tabel pola mudah dibaca
        int o = Cell.CIRCLE; // singkatan untuk circle
        for (int start = 0; start < size; start++) { // mencari part pertama
            int type = grid[row + start * dr][col + start * dc]; // jenis part pertama
            if (!Cell.isPart(type)) {
                continue; // pola dimulai dari sebuah part
            }
            int gap = 0; // jumlah cell di antara part ini dan part berikutnya
            while (start + gap + 1 < size && !Cell.isPart(grid[row + (start + gap + 1) * dr][col + (start + gap + 1) * dc])) {
                gap++; // cell ini bukan part, jadi jaraknya bertambah
            }
            if (valueAt(row + (start + gap + 1) * dr, col + (start + gap + 1) * dc) != type) {
                continue; // tidak ada part sejenis di ujung lainnya
            }
            int[][] patterns = {}; // isi yang mungkin menurut tabel
            if (type == o && gap == 2) { // o ? ? o
                patterns = new int[][] {{along, x}, {x, along}}; // satu stick sejajar, milik circle kiri atau kanan
            } else if (type == o && gap == 3) { // o ? ? ? o
                patterns = new int[][] {{along, x, x}, {x, x, along}, {x, across, x}}; // stick sejajar di ujung, atau tegak lurus di tengah
            } else if (type == along && gap == 2) { // misalnya - ? ? - pada baris
                patterns = new int[][] {{o, x}, {x, o}}; // satu circle, milik stick kiri atau kanan
            } else if (type == along && gap == 3) { // misalnya - ? ? ? - pada baris
                patterns = new int[][] {{o, x, x}, {x, x, o}, {x, o, x}, {x, across, x}}; // pemisahnya circle, atau stick tegak lurus di tengah
            } else if (type == across && gap == 3) { // misalnya I ? ? ? I pada baris
                patterns = new int[][] {{x, o, x}}; // sisi stick harus kosong, jadi pemisahnya circle di tengah
            }
            fillCommon(patterns, row + (start + 1) * dr, col + (start + 1) * dc, dr, dc); // mengisi cell yang sudah pasti menurut pola
        }
    }

    // mengisi cell yang isinya sama di semua pola yang masih cocok dengan papan
    // contoh: pola {o, x, x} dan {x, o, x} hanya sama di cell ketiga, jadi hanya cell itu yang diisi x
    // (row, col) adalah cell pertama di antara kedua part
    private void fillCommon(int[][] patterns, int row, int col, int dr, int dc) {
        int[] common = null; // isi bersama; EMPTY berarti belum pasti
        for (int[] pattern : patterns) { // memeriksa setiap pola
            boolean fits = true; // true selama pola masih cocok dengan papan
            for (int i = 0; i < pattern.length; i++) { // mencocokkan setiap cell pada pola
                int value = grid[row + i * dr][col + i * dc]; // isi papan di posisi ini
                fits &= value == Cell.EMPTY || value == pattern[i]; // cell x menolak pola yang mengisinya
            }
            if (!fits) { // pola bertentangan dengan papan
                continue; // pola gugur, lanjut ke pola berikutnya
            }
            if (common == null) { // ini pola cocok yang pertama
                common = pattern.clone(); // disalin agar tabel pola tidak berubah
            }
            for (int i = 0; i < pattern.length; i++) { // membandingkan dengan pola cocok sebelumnya
                if (common[i] != pattern[i]) { // isinya tidak sama
                    common[i] = Cell.EMPTY; // berbeda antar pola
                }
            }
        }
        for (int i = 0; common != null && i < common.length; i++) { // dilewati jika tidak ada pola yang cocok
            fill(row + i * dr, col + i * dc, common[i]); // fill mengabaikan EMPTY dan cell yang sudah terisi
        }
    }

    // 11: baris atau kolom yang sudah mencapai batas part atau batas lollipop tidak bisa ditambah
    // batas part 2(N+1)/3: paling banyak dua part menempel (satu lollipop), lalu harus ada satu cell kosong
    // batas lollipop (N+1)/2: paling rapat satu cell per lollipop, selang-seling dengan cell kosong
    // contoh batas part untuk N = 5: 2 x 6 / 3 = 4, misalnya o - x o -
    private void lineLimit(int row, int col, int dr, int dc) {
        int parts = 0; // jumlah part
        int lollipops = 0; // jumlah lollipop yang menyentuh baris atau kolom ini
        boolean complete = true; // true jika tidak ada part yang masih menunggu pasangan
        for (int i = 0; i < size; i++) { // membaca setiap cell pada baris atau kolom
            int r = row + i * dr; // baris cell ke-i
            int c = col + i * dc; // kolom cell ke-i
            if (!Cell.isPart(grid[r][c])) {
                continue; // cell tanpa part tidak dihitung
            }
            parts++; // menghitung part ini
            int mate = mateOf(r, c); // arah pasangannya, atau -1
            complete &= mate >= 0; // menjadi false jika ada part tanpa pasangan
            boolean mateBefore = mate >= 0 && DIRS[mate][0] == -dr && DIRS[mate][1] == -dc; // lollipop sudah dihitung di cell sebelumnya
            if (!mateBefore) {
                lollipops++; // dihitung sekali untuk setiap lollipop
            }
        }
        if (parts == 2 * (size + 1) / 3 || (complete && lollipops == (size + 1) / 2)) { // salah satu batas sudah tercapai
            for (int i = 0; i < size; i++) { // membaca ulang baris atau kolom
                fill(row + i * dr, col + i * dc, Cell.PROVEN_EMPTY); // sisanya pasti kosong
            }
        }
    }

    // pekerjaan pada satu baris atau kolom
    private interface LineRule {
        void apply(int row, int col, int dr, int dc); // awal baris atau kolom dan arah bacanya
    }

    // menjalankan aturan pada semua baris, lalu semua kolom
    private void forEachLine(LineRule rule) {
        for (int i = 0; i < size; i++) { // i adalah nomor baris sekaligus nomor kolom
            rule.apply(i, 0, 0, 1); // baris ke-i, dibaca ke kanan
            rule.apply(0, i, 1, 0); // kolom ke-i, dibaca ke bawah
        }
    }

    // arah pasangan yang sudah ada, atau -1 jika lollipop belum lengkap
    private int mateOf(int row, int col) {
        for (int d = 0; d < 4; d++) { // memeriksa keempat arah
            int needed = matchingPart(grid[row][col], d); // jenis pasangan yang dibutuhkan di arah ini
            if (needed != Cell.EMPTY && valueAt(row + DIRS[d][0], col + DIRS[d][1]) == needed) { // tetangga cocok sebagai pasangan
                return d; // pasangan ditemukan
            }
        }
        return -1; // belum punya pasangan
    }

    // sisi circle yang masih terbuka; kosong jika circle sudah punya stick
    private List<Integer> options(int row, int col) {
        List<Integer> result = new ArrayList<>(); // daftar arah yang terbuka
        for (int d = 0; d < 4 && mateOf(row, col) < 0; d++) { // tidak ada yang diperiksa jika sudah berpasangan
            if (valueAt(row + DIRS[d][0], col + DIRS[d][1]) == Cell.EMPTY) { // sisi ini masih ?
                result.add(d); // arah ini bisa diisi stick
            }
        }
        return result; // mengembalikan semua arah yang terbuka
    }

    // isi cell, atau -1 jika di luar papan
    private int valueAt(int row, int col) {
        return isInside(size, row, col) ? grid[row][col] : -1; // posisi diperiksa dulu agar tidak keluar dari array
    }

    // true jika di luar papan atau pasti kosong
    private boolean isClosed(int row, int col) {
        int value = valueAt(row, col); // isi cell, atau -1
        return value == -1 || value == Cell.PROVEN_EMPTY; // keduanya tidak bisa diisi part
    }

    // mengisi cell yang belum diketahui; cell lain tidak pernah ditimpa
    private void fill(int row, int col, int value) {
        if (value != Cell.EMPTY && valueAt(row, col) == Cell.EMPTY) { // hanya cell ? di dalam papan yang boleh diisi
            grid[row][col] = value; // menyimpan kesimpulan ke papan
            filled.add(row * size + col); // posisi dicatat sebagai satu angka: row * size + col
        }
    }

    // menyalin papan
    private static int[][] copy(int[][] source) {
        int[][] result = new int[source.length][]; // array baru untuk setiap baris
        for (int row = 0; row < source.length; row++) { // membaca setiap baris
            result[row] = source[row].clone(); // menyalin isi baris
        }
        return result; // mengembalikan salinan papan
    }
}
