package operator;

//nama untuk angka isi cell, harus sama dengan angka di PuzzleReader dan GridChromosome
public final class Cell {

    public static final int EMPTY = 0;        //cell kosong (tebakan kandidat), di file puzzle ditulis ?
    public static final int CIRCLE = 1;       //circle (o)
    public static final int HORIZONTAL = 2;   //stick horizontal (-)
    public static final int VERTICAL = 3;     //stick vertikal (I)
    public static final int PROVEN_EMPTY = 4; //cell yang pasti kosong (x), selalu fixed

    public static final int VALUE_COUNT = 4;  //banyaknya nilai yang boleh diisi GA (0 sampai 3, tanpa x)

    //class ini hanya berisi konstanta, jadi tidak perlu dibuat objeknya
    private Cell() {
    }

    //true jika cell berisi circle atau stick
    public static boolean isPart(int value) {
        return value == CIRCLE || value == HORIZONTAL || value == VERTICAL;
    }
}
