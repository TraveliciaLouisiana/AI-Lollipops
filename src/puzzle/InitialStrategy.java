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

    private InitialStrategy(int[][] source) {
        size = source.length;
        grid = copy(source); // papan asli tidak diubah
    }

    // menjalankan semua strategi dan mengembalikan Puzzle baru yang siap dipakai GA
    public static Puzzle apply(Puzzle puzzle) {
        List<Step> steps = solve(puzzle.getInitialGrid()); // getInitialGrid sudah berupa salinan
        if (steps.isEmpty()) {
            return puzzle; // tidak ada yang bisa disimpulkan, jadi puzzle tetap sama
        }
        return new Puzzle(puzzle.getSize(), steps.get(steps.size() - 1).grid()); // semua cell selain ? otomatis menjadi fixed
    }

    // menjalankan semua strategi dan mengembalikan langkah-langkahnya
    public static List<Step> solve(int[][] source) {
        InitialStrategy work = new InitialStrategy(source);
        List<Step> steps = new ArrayList<>();
        int strategy = 0; // nomor strategi yang sedang dicoba
        while (strategy < COUNT) {
            work.filled = new ArrayList<>(); // daftar cell dikosongkan untuk langkah baru
            work.applyStrategy(strategy);
            if (work.filled.isEmpty()) {
                strategy++; // tidak ada hasil, lanjut ke strategi berikutnya
            } else {
                steps.add(new Step(strategy, work.filled, copy(work.grid)));
                strategy = 0; // papan berubah, jadi diperiksa ulang dari awal
            }
        }
        return steps;
    }

    // menjalankan satu strategi pada seluruh papan
    private void applyStrategy(int strategy) {
        if (strategy == 6) { // strategi per baris dan kolom
            forEachLine(this::sameTypePattern);
            return;
        }
        if (strategy == 11) {
            forEachLine(this::lineLimit);
            return;
        }
        for (int row = 0; row < size; row++) { // strategi per cell
            for (int col = 0; col < size; col++) {
                int cell = grid[row][col];
                boolean stick = cell == Cell.HORIZONTAL || cell == Cell.VERTICAL;
                if (strategy == 0 && stick) {
                    blockedEnd(row, col);
                } else if (strategy == 1 && stick) {
                    stickSides(row, col);
                } else if (strategy == 2 && cell == Cell.CIRCLE) {
                    finishedLollipop(row, col);
                } else if (strategy == 3 && cell == Cell.CIRCLE) {
                    singleOption(row, col);
                } else if (strategy == 4 && cell == Cell.CIRCLE) {
                    cornerOptions(row, col);
                } else if (strategy == 5 && cell == Cell.EMPTY) {
                    noPartner(row, col);
                } else if (strategy == 7 && stick) {
                    knight(row, col);
                } else if (strategy == 8 && cell == Cell.CIRCLE) {
                    hourglass(row, col);
                } else if (strategy == 9 && cell == Cell.EMPTY) {
                    neighbour(row, col);
                } else if (strategy == 10 && Cell.isPart(cell)) {
                    facing(row, col);
                } else if (strategy == 12 && cell == Cell.EMPTY) {
                    twoSticks(row, col);
                }
            }
        }
    }

    // 0: satu ujung stick di luar papan atau x, jadi circle pasti di ujung lainnya
    private void blockedEnd(int row, int col) {
        if (mateOf(row, col) >= 0) {
            return; // stick sudah punya circle
        }
        for (int d = 0; d < 4; d++) {
            int opposite = d ^ 1; // pasangan arah: atas-bawah dan kiri-kanan
            if (matchingPart(grid[row][col], d) == Cell.CIRCLE && isClosed(row + DIRS[d][0], col + DIRS[d][1])) {
                fill(row + DIRS[opposite][0], col + DIRS[opposite][1], Cell.CIRCLE);
            }
        }
    }

    // 1: kedua sisi panjang stick pasti kosong
    private void stickSides(int row, int col) {
        for (int d = 0; d < 4; d++) {
            if (matchingPart(grid[row][col], d) == Cell.EMPTY) { // arah ini bukan ujung stick
                fill(row + DIRS[d][0], col + DIRS[d][1], Cell.PROVEN_EMPTY);
            }
        }
    }

    // 2: semua tetangga lollipop yang lengkap pasti kosong, termasuk tiga sisi lain circle
    private void finishedLollipop(int row, int col) {
        int mate = mateOf(row, col);
        if (mate < 0) {
            return; // lollipop belum lengkap
        }
        for (int[] dir : DIRS) {
            fill(row + dir[0], col + dir[1], Cell.PROVEN_EMPTY); // tetangga circle
            fill(row + DIRS[mate][0] + dir[0], col + DIRS[mate][1] + dir[1], Cell.PROVEN_EMPTY); // tetangga stick
        }
    }

    // 3: circle yang hanya punya satu sisi terbuka langsung dipasangkan
    private void singleOption(int row, int col) {
        List<Integer> options = options(row, col);
        if (options.size() == 1) {
            int d = options.get(0);
            fill(row + DIRS[d][0], col + DIRS[d][1], matchingPart(Cell.CIRCLE, d));
        }
    }

    // 4: dua sisi terbuka yang membentuk sudut membuat cell diagonal di antaranya kosong
    private void cornerOptions(int row, int col) {
        List<Integer> options = options(row, col);
        if (options.size() == 2 && options.get(0) < 2 && options.get(1) >= 2) { // satu arah vertikal dan satu horizontal
            fill(row + DIRS[options.get(0)][0], col + DIRS[options.get(1)][1], Cell.PROVEN_EMPTY);
        }
    }

    // 5: cell yang semua tetangganya x tidak bisa menjadi lollipop
    private void noPartner(int row, int col) {
        for (int[] dir : DIRS) {
            if (!isClosed(row + dir[0], col + dir[1])) {
                return; // masih ada tetangga yang mungkin menjadi pasangan
            }
        }
        fill(row, col, Cell.PROVEN_EMPTY);
    }

    // 7: circle dan stick berposisi seperti langkah kuda, jadi cell sudutnya (ujung stick) tidak bisa circle
    private void knight(int row, int col) {
        for (int d = 0; d < 4; d++) {
            if (matchingPart(grid[row][col], d) != Cell.CIRCLE) {
                continue; // hanya ujung stick
            }
            int jointRow = row + DIRS[d][0]; // cell sudut
            int jointCol = col + DIRS[d][1];
            for (int side = 0; side < 4; side++) {
                boolean turns = side / 2 != d / 2; // kaki panjang tegak lurus dengan stick
                if (turns && valueAt(jointRow + 2 * DIRS[side][0], jointCol + 2 * DIRS[side][1]) == Cell.CIRCLE
                        && !Cell.isPart(valueAt(jointRow + DIRS[side][0], jointCol + DIRS[side][1]))) {
                    fill(jointRow, jointCol, Cell.PROVEN_EMPTY);
                }
            }
        }
    }

    // 8: dua circle yang bersentuhan diagonal membuat dua cell bersama dan dua cell diagonal luarnya kosong
    private void hourglass(int row, int col) {
        for (int side = -1; side <= 1; side += 2) { // circle kedua di kiri bawah atau kanan bawah
            if (valueAt(row + 1, col + side) == Cell.CIRCLE) {
                fill(row, col + side, Cell.PROVEN_EMPTY); // cell yang menempel pada kedua circle
                fill(row + 1, col, Cell.PROVEN_EMPTY);
                fill(row - 1, col - side, Cell.PROVEN_EMPTY); // cell luar, turunan dari strategi 4
                fill(row + 2, col + 2 * side, Cell.PROVEN_EMPTY);
            }
        }
    }

    // 9: cell yang menempel pada circle sekaligus ditunjuk ujung stick pasti kosong
    private void neighbour(int row, int col) {
        boolean circle = false; // true jika menempel pada circle
        boolean pointed = false; // true jika ada stick yang mengarah ke cell ini
        for (int d = 0; d < 4; d++) {
            int value = valueAt(row + DIRS[d][0], col + DIRS[d][1]);
            circle |= value == Cell.CIRCLE;
            pointed |= value == matchingPart(Cell.CIRCLE, d); // stick yang searah dengan arah tetangganya
        }
        if (circle && pointed) {
            fill(row, col, Cell.PROVEN_EMPTY);
        }
    }

    // 10: calon pasangan dicoret jika akan berhadapan dengan part sejenis dan hanya dipisahkan x
    private void facing(int row, int col) {
        if (mateOf(row, col) >= 0) {
            return; // lollipop sudah lengkap
        }
        for (int d = 0; d < 4; d++) {
            int mate = matchingPart(grid[row][col], d);
            int r = row + DIRS[d][0]; // posisi calon pasangan
            int c = col + DIRS[d][1];
            if (mate == Cell.EMPTY || valueAt(r, c) != Cell.EMPTY) {
                continue; // bukan calon pasangan
            }
            for (int[] dir : DIRS) {
                int nextRow = r + dir[0]; // mencari part berikutnya dari posisi calon
                int nextCol = c + dir[1];
                while (valueAt(nextRow, nextCol) == Cell.PROVEN_EMPTY) {
                    nextRow += dir[0];
                    nextCol += dir[1];
                }
                if (valueAt(nextRow, nextCol) == mate) {
                    fill(r, c, Cell.PROVEN_EMPTY); // tetangga part hanya boleh pasangannya atau kosong
                }
            }
        }
    }

    // 12: cell yang ditunjuk stick vertikal dan horizontal sekaligus pasti kosong, karena circle di sana menempel pada keduanya
    private void twoSticks(int row, int col) {
        boolean vertical = valueAt(row - 1, col) == Cell.VERTICAL || valueAt(row + 1, col) == Cell.VERTICAL; // dari atas atau bawah
        boolean horizontal = valueAt(row, col - 1) == Cell.HORIZONTAL || valueAt(row, col + 1) == Cell.HORIZONTAL; // dari kiri atau kanan
        if (vertical && horizontal) {
            fill(row, col, Cell.PROVEN_EMPTY);
        }
    }

    // 6: tabel pola dua part sejenis dengan jarak 2 atau 3; cell yang sama di semua pola yang tersisa pasti benar
    private void sameTypePattern(int row, int col, int dr, int dc) {
        int along = dc == 1 ? Cell.HORIZONTAL : Cell.VERTICAL; // stick yang sejajar dengan baris atau kolom
        int across = dc == 1 ? Cell.VERTICAL : Cell.HORIZONTAL; // stick yang tegak lurus
        int x = Cell.PROVEN_EMPTY;
        int o = Cell.CIRCLE;
        for (int start = 0; start < size; start++) {
            int type = grid[row + start * dr][col + start * dc];
            if (!Cell.isPart(type)) {
                continue; // pola dimulai dari sebuah part
            }
            int gap = 0; // jumlah cell sampai part berikutnya
            while (start + gap + 1 < size && !Cell.isPart(grid[row + (start + gap + 1) * dr][col + (start + gap + 1) * dc])) {
                gap++;
            }
            if (valueAt(row + (start + gap + 1) * dr, col + (start + gap + 1) * dc) != type) {
                continue; // tidak ada part sejenis di ujung lainnya
            }
            int[][] patterns = {}; // isi yang mungkin menurut tabel
            if (type == o && gap == 2) {
                patterns = new int[][] {{along, x}, {x, along}};
            } else if (type == o && gap == 3) {
                patterns = new int[][] {{along, x, x}, {x, x, along}, {x, across, x}};
            } else if (type == along && gap == 2) {
                patterns = new int[][] {{o, x}, {x, o}};
            } else if (type == along && gap == 3) {
                patterns = new int[][] {{o, x, x}, {x, x, o}, {x, o, x}, {x, across, x}};
            } else if (type == across && gap == 3) {
                patterns = new int[][] {{x, o, x}};
            }
            fillCommon(patterns, row + (start + 1) * dr, col + (start + 1) * dc, dr, dc);
        }
    }

    // mengisi cell yang isinya sama di semua pola yang masih cocok dengan papan
    private void fillCommon(int[][] patterns, int row, int col, int dr, int dc) {
        int[] common = null; // isi bersama; EMPTY berarti belum pasti
        for (int[] pattern : patterns) {
            boolean fits = true;
            for (int i = 0; i < pattern.length; i++) {
                int value = grid[row + i * dr][col + i * dc];
                fits &= value == Cell.EMPTY || value == pattern[i]; // cell x menolak pola yang mengisinya
            }
            if (!fits) {
                continue;
            }
            if (common == null) {
                common = pattern.clone();
            }
            for (int i = 0; i < pattern.length; i++) {
                if (common[i] != pattern[i]) {
                    common[i] = Cell.EMPTY; // berbeda antar pola
                }
            }
        }
        for (int i = 0; common != null && i < common.length; i++) {
            fill(row + i * dr, col + i * dc, common[i]);
        }
    }

    // 11: baris atau kolom yang sudah mencapai batas part atau batas lollipop tidak bisa ditambah
    private void lineLimit(int row, int col, int dr, int dc) {
        int parts = 0; // jumlah part
        int lollipops = 0; // jumlah lollipop lengkap yang menyentuh baris
        boolean complete = true; // true jika tidak ada part yang masih menunggu pasangan
        for (int i = 0; i < size; i++) {
            int r = row + i * dr;
            int c = col + i * dc;
            if (!Cell.isPart(grid[r][c])) {
                continue;
            }
            parts++;
            int mate = mateOf(r, c);
            complete &= mate >= 0;
            boolean mateBefore = mate >= 0 && DIRS[mate][0] == -dr && DIRS[mate][1] == -dc; // pasangannya sudah dihitung
            if (!mateBefore) {
                lollipops++;
            }
        }
        if (parts == 2 * (size + 1) / 3 || (complete && lollipops == (size + 1) / 2)) {
            for (int i = 0; i < size; i++) {
                fill(row + i * dr, col + i * dc, Cell.PROVEN_EMPTY); // sisanya pasti kosong
            }
        }
    }

    // pekerjaan pada satu baris atau kolom
    private interface LineRule {
        void apply(int row, int col, int dr, int dc);
    }

    // menjalankan aturan pada semua baris, lalu semua kolom
    private void forEachLine(LineRule rule) {
        for (int i = 0; i < size; i++) {
            rule.apply(i, 0, 0, 1);
            rule.apply(0, i, 1, 0);
        }
    }

    // arah pasangan yang sudah ada, atau -1 jika lollipop belum lengkap
    private int mateOf(int row, int col) {
        for (int d = 0; d < 4; d++) {
            int needed = matchingPart(grid[row][col], d);
            if (needed != Cell.EMPTY && valueAt(row + DIRS[d][0], col + DIRS[d][1]) == needed) {
                return d;
            }
        }
        return -1;
    }

    // sisi circle yang masih terbuka; kosong jika circle sudah punya stick
    private List<Integer> options(int row, int col) {
        List<Integer> result = new ArrayList<>();
        for (int d = 0; d < 4 && mateOf(row, col) < 0; d++) {
            if (valueAt(row + DIRS[d][0], col + DIRS[d][1]) == Cell.EMPTY) {
                result.add(d);
            }
        }
        return result;
    }

    // isi cell, atau -1 jika di luar papan
    private int valueAt(int row, int col) {
        return isInside(size, row, col) ? grid[row][col] : -1;
    }

    // true jika di luar papan atau pasti kosong
    private boolean isClosed(int row, int col) {
        int value = valueAt(row, col);
        return value == -1 || value == Cell.PROVEN_EMPTY;
    }

    // mengisi cell yang belum diketahui; cell lain tidak pernah ditimpa
    private void fill(int row, int col, int value) {
        if (value != Cell.EMPTY && valueAt(row, col) == Cell.EMPTY) {
            grid[row][col] = value;
            filled.add(row * size + col); // dicatat untuk ditampilkan
        }
    }

    // menyalin papan
    private static int[][] copy(int[][] source) {
        int[][] result = new int[source.length][];
        for (int row = 0; row < source.length; row++) {
            result[row] = source[row].clone();
        }
        return result;
    }
}
