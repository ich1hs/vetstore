import java.util.*;

/**
 * PROJECT ALGORITMA DAN PEMROGRAMAN
 * Tema : Sistem Manajemen Klinik & Pet Shop Hewan (Vet Store)
 *
 * Materi yang diterapkan:
 *  1. Sorting   : Bubble, Selection, Insertion, Merge (dibuat sendiri)
 *  2. Searching : Sequential Search & Binary Search
 *  3. BST       : Insert, Search, Inorder, Predecessor, Successor
 *  4. Greedy    : (a) Optimasi restock produk berdasarkan rasio profit/modal
 *                 (b) Rute layanan home-visit dokter hewan (Nearest Neighbor)
 *  5. Huffman   : Pembentukan pohon Huffman, encoding, dan decoding katalog
 *  6. Graph     : Rute terpendek antarwilayah layanan Malang Raya (Dijkstra)
 *
 * Data: data tiruan (dummy data) buatan sendiri (24 produk & 10 lokasi Malang Raya).
 * Jarak antarwilayah hanya perkiraan untuk keperluan simulasi.
 */
public class SistemVetStore {

    // =====================================================================
    //  MODEL DATA
    // =====================================================================
    static class Produk {
        int kode;
        String nama, kategori, hewan;
        int hargaBeli;  // modal per unit (Rupiah)
        int hargaJual;  // harga jual per unit (Rupiah)
        int stok;       // jumlah unit tersedia

        Produk(int kode, String nama, String kategori, String hewan, int hargaBeli, int hargaJual, int stok) {
            this.kode = kode;
            this.nama = nama;
            this.kategori = kategori;
            this.hewan = hewan;
            this.hargaBeli = hargaBeli;
            this.hargaJual = hargaJual;
            this.stok = stok;
        }

        int profit() {
            return hargaJual - hargaBeli;
        }

        double rasioProfit() {
            return (double) profit() / hargaBeli; // rasio keuntungan terhadap modal
        }
    }

    // 24 data produk & layanan Vet Store (urutan awal sengaja acak)
    static Produk[] data = {
        new Produk(2015, "Royal Canin Kitten 2kg",   "Pakan",      "Kucing",  195000, 245000, 25),
        new Produk(2003, "Whiskas Tuna 1,2kg",       "Pakan",      "Kucing",   58000,  75000, 45),
        new Produk(2021, "Pedigree Adult 3kg",       "Pakan",      "Anjing",  125000, 160000, 20),
        new Produk(2008, "Pro Plan Puppy 2,5kg",     "Pakan",      "Anjing",  240000, 295000, 15),
        new Produk(2019, "Susu KMR Kucing 200g",     "Pakan",      "Kucing",   85000, 115000, 30),
        new Produk(2001, "Obat Cacing Drontal",      "Obat",       "Kucing",   22000,  38000, 60),
        new Produk(2012, "Tetes Kutu Revolution",    "Obat",       "Kucing",   95000, 135000, 35),
        new Produk(2006, "Salep Jamur Scabies",      "Obat",       "Semua",    28000,  50000, 40),
        new Produk(2023, "Vitamin Nutri-Plus Gel",   "Obat",       "Semua",   110000, 150000, 22),
        new Produk(2010, "Obat Diare Kaopectate",    "Obat",       "Semua",    32000,  52000, 30),
        new Produk(2017, "Vaksin Tricat F3",         "Vaksin",     "Kucing",  120000, 185000, 18),
        new Produk(2004, "Vaksin Rabies Hewan",      "Vaksin",     "Semua",    65000, 110000, 25),
        new Produk(2022, "Vaksin DHPPi Anjing",      "Vaksin",     "Anjing",  140000, 210000, 14),
        new Produk(2009, "Infus RL Hewan 500ml",     "Vaksin",     "Semua",    18000,  35000, 50),
        new Produk(2014, "Shampo Anti Kutu 250ml",   "Grooming",   "Semua",    35000,  58000, 40),
        new Produk(2002, "Shampo Jamur Medicated",   "Grooming",   "Semua",    48000,  78000, 32),
        new Produk(2020, "Sisir Slicker Bulu",       "Grooming",   "Semua",    25000,  45000, 38),
        new Produk(2007, "Gunting Kuku Hewan",       "Grooming",   "Semua",    20000,  38000, 42),
        new Produk(2013, "Pasir Gumpal Wangi 10L",   "Perawatan",  "Kucing",   52000,  72000, 55),
        new Produk(2018, "Tisu Basah Antiseptik",    "Perawatan",  "Semua",    15000,  28000, 70),
        new Produk(2005, "Pembersih Telinga 60ml",   "Perawatan",  "Semua",    30000,  50000, 36),
        new Produk(2011, "Pet Cargo Sedang",         "Aksesoris",  "Kucing",  135000, 185000, 12),
        new Produk(2016, "Kalung Lonceng Kucing",    "Aksesoris",  "Kucing",   12000,  25000, 65),
        new Produk(2024, "Tali Tuntun Harness",      "Aksesoris",  "Anjing",   42000,  68000, 28)
    };

    static Scanner sc = new Scanner(System.in);
    static long cmp = 0; // penghitung jumlah perbandingan pada sorting

    // =====================================================================
    //  UTILITAS INPUT / OUTPUT
    // =====================================================================
    static int bacaInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String s = sc.nextLine().trim();
            try {
                int v = Integer.parseInt(s);
                if (v >= min && v <= max) return v;
            } catch (NumberFormatException e) { /* diabaikan */ }
            System.out.println("Input tidak valid (masukkan angka " + min + "-" + max + ").");
        }
    }

    static String bacaTeks(String prompt) {
        System.out.print(prompt);
        return sc.nextLine();
    }

    static String rp(long x) {
        String s = Long.toString(x);
        StringBuilder sb = new StringBuilder();
        int c = 0;
        for (int i = s.length() - 1; i >= 0; i--) {
            sb.append(s.charAt(i));
            if (++c % 3 == 0 && i > 0) sb.append('.');
        }
        return "Rp" + sb.reverse();
    }

    static void cetakTabel(Produk[] arr) {
        String garis = "+------+------------------------+-----------+--------+------------+------------+------+";
        System.out.println(garis);
        System.out.printf("| %-4s | %-22s | %-9s | %-6s | %-10s | %-10s | %-4s |%n",
                "Kode", "Nama Produk", "Kategori", "Hewan", "Modal", "Harga Jual", "Stok");
        System.out.println(garis);
        for (Produk p : arr) {
            System.out.printf("| %-4d | %-22s | %-9s | %-6s | %10s | %10s | %4d |%n",
                    p.kode, p.nama, p.kategori, p.hewan, rp(p.hargaBeli), rp(p.hargaJual), p.stok);
        }
        System.out.println(garis);
    }

    // =====================================================================
    //  1. SORTING (dibuat sendiri, tanpa Arrays.sort / Collections.sort)
    // =====================================================================
    interface AlgoritmaSort {
        String nama();
        void urutkan(Produk[] a, int k, boolean asc);
    }

    static AlgoritmaSort[] daftarSort = {
        new AlgoritmaSort() {
            public String nama() { return "Bubble Sort"; }
            public void urutkan(Produk[] a, int k, boolean asc) { bubbleSort(a, k, asc); }
        },
        new AlgoritmaSort() {
            public String nama() { return "Selection Sort"; }
            public void urutkan(Produk[] a, int k, boolean asc) { selectionSort(a, k, asc); }
        },
        new AlgoritmaSort() {
            public String nama() { return "Insertion Sort"; }
            public void urutkan(Produk[] a, int k, boolean asc) { insertionSort(a, k, asc); }
        },
        new AlgoritmaSort() {
            public String nama() { return "Merge Sort"; }
            public void urutkan(Produk[] a, int k, boolean asc) { mergeSort(a, 0, a.length - 1, k, asc); }
        }
    };

    // kriteria: 1=Kode 2=Nama 3=Harga Jual 4=Stok 5=Profit/Unit 6=Rasio Profit/Modal
    static int bandingkan(Produk a, Produk b, int k) {
        cmp++;
        switch (k) {
            case 1:  return Integer.compare(a.kode, b.kode);
            case 2:  return a.nama.compareToIgnoreCase(b.nama);
            case 3:  return Integer.compare(a.hargaJual, b.hargaJual);
            case 4:  return Integer.compare(a.stok, b.stok);
            case 5:  return Integer.compare(a.profit(), b.profit());
            default: return Double.compare(a.rasioProfit(), b.rasioProfit());
        }
    }

    static boolean urutSalah(Produk a, Produk b, int k, boolean asc) {
        int h = bandingkan(a, b, k);
        return asc ? h > 0 : h < 0;
    }

    static void bubbleSort(Produk[] a, int k, boolean asc) {
        int n = a.length;
        for (int i = 0; i < n - 1; i++) {
            boolean tukar = false;
            for (int j = 0; j < n - 1 - i; j++) {
                if (urutSalah(a[j], a[j + 1], k, asc)) {
                    Produk t = a[j]; a[j] = a[j + 1]; a[j + 1] = t;
                    tukar = true;
                }
            }
            if (!tukar) break;
        }
    }

    static void selectionSort(Produk[] a, int k, boolean asc) {
        int n = a.length;
        for (int i = 0; i < n - 1; i++) {
            int idx = i;
            for (int j = i + 1; j < n; j++) {
                if (urutSalah(a[idx], a[j], k, asc)) idx = j;
            }
            Produk t = a[i]; a[i] = a[idx]; a[idx] = t;
        }
    }

    static void insertionSort(Produk[] a, int k, boolean asc) {
        for (int i = 1; i < a.length; i++) {
            Produk key = a[i];
            int j = i - 1;
            while (j >= 0 && urutSalah(a[j], key, k, asc)) {
                a[j + 1] = a[j];
                j--;
            }
            a[j + 1] = key;
        }
    }

    static void mergeSort(Produk[] a, int l, int r, int k, boolean asc) {
        if (l >= r) return;
        int m = (l + r) / 2;
        mergeSort(a, l, m, k, asc);
        mergeSort(a, m + 1, r, k, asc);
        Produk[] tmp = new Produk[r - l + 1];
        int i = l, j = m + 1, t = 0;
        while (i <= m && j <= r) {
            if (!urutSalah(a[i], a[j], k, asc)) tmp[t++] = a[i++];
            else tmp[t++] = a[j++];
        }
        while (i <= m) tmp[t++] = a[i++];
        while (j <= r) tmp[t++] = a[j++];
        for (t = 0; t < tmp.length; t++) a[l + t] = tmp[t];
    }

    static void jalankanSort(int alg, Produk[] a, int k, boolean asc) {
        switch (alg) {
            case 1: bubbleSort(a, k, asc); break;
            case 2: selectionSort(a, k, asc); break;
            case 3: insertionSort(a, k, asc); break;
            default: mergeSort(a, 0, a.length - 1, k, asc);
        }
    }

    static void menuSorting() {
        String[] namaAlg = {"", "Bubble Sort", "Selection Sort", "Insertion Sort", "Merge Sort"};
        System.out.println("\n=== SORTING PRODUK VET STORE ===");
        System.out.println("1. Bubble Sort");
        System.out.println("2. Selection Sort");
        System.out.println("3. Insertion Sort");
        System.out.println("4. Merge Sort");
        System.out.println("5. Bandingkan semua algoritma");
        int alg = bacaInt("Pilih algoritma: ", 1, 5);
        System.out.println("Kriteria: 1.Kode  2.Nama  3.Harga Jual  4.Stok  5.Profit  6.Rasio Profit/Modal");
        int k = bacaInt("Pilih kriteria: ", 1, 6);
        boolean asc = bacaInt("Urutan (1=Naik, 2=Turun): ", 1, 2) == 1;

        if (alg == 5) {
            System.out.println("\nPerbandingan algoritma (data sama, kriteria sama):");
            System.out.printf("%-16s %-18s %-14s%n", "Algoritma", "Jml Perbandingan", "Waktu (ns)");
            Produk[] hasil = null;
            for (int a = 1; a <= 4; a++) {
                Produk[] c = data.clone();
                cmp = 0;
                long t0 = System.nanoTime();
                jalankanSort(a, c, k, asc);
                long dt = System.nanoTime() - t0;
                System.out.printf("%-16s %-18d %-14d%n", namaAlg[a], cmp, dt);
                hasil = c;
            }
            System.out.println("\nHasil pengurutan:");
            cetakTabel(hasil);
        } else {
            Produk[] c = data.clone();
            cmp = 0;
            long t0 = System.nanoTime();
            jalankanSort(alg, c, k, asc);
            long dt = System.nanoTime() - t0;
            System.out.println("\nHasil " + namaAlg[alg] + ":");
            cetakTabel(c);
            System.out.println("Jumlah perbandingan: " + cmp + " | Waktu: " + dt + " ns");
        }
    }

    // =====================================================================
    //  2. SEARCHING
    // =====================================================================
    static void menuSearching() {
        System.out.println("\n=== SEARCHING PRODUK VET STORE ===");
        System.out.println("1. Sequential Search (berdasarkan kata kunci nama)");
        System.out.println("2. Sequential Search (berdasarkan kode produk)");
        System.out.println("3. Binary Search (berdasarkan kode produk)");
        int p = bacaInt("Pilih: ", 1, 3);

        if (p == 1) {
            String kw = bacaTeks("Masukkan kata kunci nama: ").trim().toLowerCase();
            ArrayList<Produk> hasil = new ArrayList<>();
            int langkah = 0;
            for (Produk item : data) {
                langkah++;
                if (item.nama.toLowerCase().contains(kw)) hasil.add(item);
            }
            System.out.println("Jumlah elemen diperiksa: " + langkah);
            if (hasil.isEmpty()) System.out.println("Produk tidak ditemukan.");
            else cetakTabel(hasil.toArray(new Produk[0]));

        } else if (p == 2) {
            int kode = bacaInt("Masukkan kode produk: ", 1, 999999);
            int langkah = 0;
            Produk ketemu = null;
            for (Produk item : data) {
                langkah++;
                if (item.kode == kode) { ketemu = item; break; }
            }
            System.out.println("Jumlah elemen diperiksa: " + langkah);
            if (ketemu == null) System.out.println("Produk tidak ditemukan.");
            else cetakTabel(new Produk[]{ketemu});

        } else {
            int kode = bacaInt("Masukkan kode produk: ", 1, 999999);
            Produk[] s = data.clone();
            mergeSort(s, 0, s.length - 1, 1, true);
            System.out.println("(Data diurutkan berdasarkan kode terlebih dahulu dengan Merge Sort)");
            int lo = 0, hi = s.length - 1, langkah = 0;
            Produk ketemu = null;
            while (lo <= hi) {
                int mid = (lo + hi) / 2;
                langkah++;
                System.out.printf("Langkah %d: low=%d, high=%d, mid=%d -> Kode %d%n",
                        langkah, lo, hi, mid, s[mid].kode);
                if (s[mid].kode == kode) { ketemu = s[mid]; break; }
                else if (s[mid].kode < kode) lo = mid + 1;
                else hi = mid - 1;
            }
            if (ketemu == null) System.out.println("Produk tidak ditemukan (" + langkah + " langkah).");
            else {
                System.out.println("Ditemukan dalam " + langkah + " langkah.");
                cetakTabel(new Produk[]{ketemu});
            }
        }
    }

    // =====================================================================
    //  3. BINARY SEARCH TREE (kunci = Kode produk)
    // =====================================================================
    static class Node {
        Produk p;
        Node kiri, kanan;
        Node(Produk p) { this.p = p; }
    }

    static Node root = null;

    static Node insert(Node n, Produk p) {
        if (n == null) return new Node(p);
        if (p.kode < n.p.kode) n.kiri = insert(n.kiri, p);
        else if (p.kode > n.p.kode) n.kanan = insert(n.kanan, p);
        return n;
    }

    static void bangunBST() {
        root = null;
        for (Produk p : data) root = insert(root, p);
    }

    static void inorder(Node n, ArrayList<Produk> out) {
        if (n == null) return;
        inorder(n.kiri, out);
        out.add(n.p);
        inorder(n.kanan, out);
    }

    static Node successor(int x) {
        Node cur = root, hasil = null;
        while (cur != null) {
            if (x < cur.p.kode) { hasil = cur; cur = cur.kiri; }
            else cur = cur.kanan;
        }
        return hasil;
    }

    static Node predecessor(int x) {
        Node cur = root, hasil = null;
        while (cur != null) {
            if (x > cur.p.kode) { hasil = cur; cur = cur.kanan; }
            else cur = cur.kiri;
        }
        return hasil;
    }

    static void cetakPohon(Node n, int level) {
        if (n == null) return;
        cetakPohon(n.kanan, level + 1);
        System.out.println("      ".repeat(level) + n.p.kode);
        cetakPohon(n.kiri, level + 1);
    }

    static void menuBST() {
        System.out.println("\n=== BINARY SEARCH TREE (kunci: Kode Produk) ===");
        System.out.println("1. Tampilkan struktur pohon");
        System.out.println("2. Search");
        System.out.println("3. Inorder Traversal");
        System.out.println("4. Predecessor");
        System.out.println("5. Successor");
        int p = bacaInt("Pilih: ", 1, 5);

        if (p == 1) {
            System.out.println("\nStruktur pohon (putar 90 derajat: kanan di atas, kiri di bawah):\n");
            cetakPohon(root, 0);
        } else if (p == 3) {
            ArrayList<Produk> hasil = new ArrayList<>();
            inorder(root, hasil);
            System.out.println("\nInorder (otomatis terurut berdasarkan Kode Produk):");
            cetakTabel(hasil.toArray(new Produk[0]));
        } else {
            int kode = bacaInt("Masukkan kode produk: ", 1, 999999);
            if (p == 2) {
                Node cur = root;
                StringBuilder jalur = new StringBuilder();
                while (cur != null) {
                    jalur.append(cur.p.kode);
                    if (kode == cur.p.kode) break;
                    jalur.append(" -> ");
                    cur = kode < cur.p.kode ? cur.kiri : cur.kanan;
                }
                System.out.println("Jalur pencarian: " + jalur + (cur == null ? " -> null" : ""));
                if (cur == null) System.out.println("Kode tidak ditemukan di BST.");
                else cetakTabel(new Produk[]{cur.p});
            } else if (p == 4) {
                Node n = predecessor(kode);
                if (n == null) System.out.println("Tidak ada predecessor (Kode " + kode + " adalah yang terkecil).");
                else { System.out.println("Predecessor dari " + kode + ":"); cetakTabel(new Produk[]{n.p}); }
            } else {
                Node n = successor(kode);
                if (n == null) System.out.println("Tidak ada successor (Kode " + kode + " adalah yang terbesar).");
                else { System.out.println("Successor dari " + kode + ":"); cetakTabel(new Produk[]{n.p}); }
            }
        }
    }

    // =====================================================================
    //  4. GREEDY
    // =====================================================================
    static void menuGreedy() {
        System.out.println("\n=== ALGORITMA GREEDY VET STORE ===");
        System.out.println("1. Optimasi restock produk (anggaran terbatas, greedy rasio profit/modal)");
        System.out.println("2. Rute home-visit dokter hewan / antar pesanan (Nearest Neighbor)");
        int p = bacaInt("Pilih: ", 1, 2);
        if (p == 1) greedyRestock();
        else greedyRuteHomeVisit();
    }

    static void greedyRestock() {
        int anggaran = bacaInt("Masukkan anggaran restock (Rp): ", 15000, 100000000);
        int batasPerItem = bacaInt("Batas maks unit per produk (misal 10): ", 1, 100);
        Produk[] c = data.clone();
        mergeSort(c, 0, c.length - 1, 6, false); // urutkan rasio profit/modal menurun
        int sisa = anggaran;
        long totalModal = 0, totalProfit = 0;
        int totalUnit = 0;

        System.out.println("\nProduk diurutkan berdasarkan rasio profit/modal (tertinggi dulu).");
        System.out.println("Strategi greedy: beli produk dengan rasio margin tertinggi sebanyak mungkin.\n");
        String garis = "+------+------------------------+--------+------+------------+------------+";
        System.out.println(garis);
        System.out.printf("| %-4s | %-22s | %-6s | %-4s | %-10s | %-10s |%n",
                "Kode", "Nama Produk", "Margin", "Unit", "TotalModal", "Est.Profit");
        System.out.println(garis);
        for (Produk p : c) {
            int unit = Math.min(batasPerItem, sisa / p.hargaBeli);
            if (unit <= 0) continue;
            long modal = (long) unit * p.hargaBeli;
            long prof = (long) unit * p.profit();
            sisa -= (int) modal;
            totalModal += modal;
            totalProfit += prof;
            totalUnit += unit;
            System.out.printf("| %-4d | %-22s | %5.1f%% | %4d | %10s | %10s |%n",
                    p.kode, p.nama, p.rasioProfit() * 100.0, unit, rp(modal), rp(prof));
            if (sisa < 12000) break; // tidak ada produk bermodal di bawah Rp12.000
        }
        System.out.println(garis);
        System.out.printf("Total unit dibeli : %d unit%n", totalUnit);
        System.out.println("Total modal       : " + rp(totalModal) + " dari " + rp(anggaran) + " (sisa " + rp(sisa) + ")");
        System.out.println("Estimasi profit   : " + rp(totalProfit));
        System.out.println("Catatan: strategi greedy cepat dan praktis, tetapi tidak selalu menjamin solusi");
        System.out.println("         optimal mutlak untuk pembelian unit utuh (0/1 knapsack).");
    }

    static void greedyRuteHomeVisit() {
        int n = lokasi.length;
        int[][] d = hitungSemuaJarak();
        cetakDaftarLokasi();
        String in = bacaTeks("Masukkan nomor wilayah tujuan dipisah spasi (kosong = semua): ").trim();
        ArrayList<Integer> tujuan = new ArrayList<>();
        if (in.isEmpty()) {
            for (int i = 1; i < n; i++) tujuan.add(i);
        } else {
            for (String tok : in.split("\\s+")) {
                try {
                    int v = Integer.parseInt(tok);
                    if (v >= 1 && v < n && !tujuan.contains(v)) tujuan.add(v);
                } catch (NumberFormatException e) { /* abaikan */ }
            }
        }
        if (tujuan.isEmpty()) { System.out.println("Tidak ada tujuan valid."); return; }

        int cur = 0, total = 0, langkah = 0;
        StringBuilder rute = new StringBuilder(lokasi[0]);
        System.out.println("\nProses greedy (selalu pilih wilayah pasien terdekat dari posisi saat ini):");
        while (!tujuan.isEmpty()) {
            int best = 0;
            for (int i = 1; i < tujuan.size(); i++) {
                if (d[cur][tujuan.get(i)] < d[cur][tujuan.get(best)]) best = i;
            }
            int nxt = tujuan.get(best);
            langkah++;
            System.out.printf("Langkah %d: %s -> %s (%d km)%n", langkah, lokasi[cur], lokasi[nxt], d[cur][nxt]);
            total += d[cur][nxt];
            rute.append(" -> ").append(lokasi[nxt]);
            cur = nxt;
            tujuan.remove(best);
        }
        total += d[cur][0];
        rute.append(" -> ").append(lokasi[0]);
        System.out.printf("Kembali ke klinik: %s -> %s (%d km)%n", lokasi[cur], lokasi[0], d[cur][0]);
        System.out.println("\nRute  : " + rute);
        System.out.println("Total : " + total + " km");
    }

    // =====================================================================
    //  5. HUFFMAN CODING
    // =====================================================================
    static class HNode {
        char ch;
        int freq;
        HNode kiri, kanan;
        boolean daun() { return kiri == null && kanan == null; }
    }

    static int indeksMin(ArrayList<HNode> list, int lewati) {
        int idx = -1;
        for (int i = 0; i < list.size(); i++) {
            if (i == lewati) continue;
            if (idx == -1 || list.get(i).freq < list.get(idx).freq) idx = i;
        }
        return idx;
    }

    static void buatKode(HNode n, String awalan, LinkedHashMap<Character, String> kode) {
        if (n == null) return;
        if (n.daun()) {
            kode.put(n.ch, awalan.isEmpty() ? "0" : awalan);
            return;
        }
        buatKode(n.kiri, awalan + "0", kode);
        buatKode(n.kanan, awalan + "1", kode);
    }

    static String namaChar(char c) {
        return c == ' ' ? "spasi" : String.valueOf(c);
    }

    static void menuHuffman() {
        System.out.println("\n=== HUFFMAN CODING KATALOG VET STORE ===");
        System.out.println("1. Teks = gabungan seluruh nama produk");
        System.out.println("2. Teks = gabungan kategori dan jenis hewan");
        System.out.println("3. Teks bebas (input sendiri)");
        int p = bacaInt("Pilih sumber teks: ", 1, 3);
        StringBuilder sb = new StringBuilder();
        if (p == 1) {
            for (int i = 0; i < data.length; i++) {
                if (i > 0) sb.append(' ');
                sb.append(data[i].nama);
            }
        } else if (p == 2) {
            for (int i = 0; i < data.length; i++) {
                if (i > 0) sb.append(' ');
                sb.append(data[i].kategori).append('-').append(data[i].hewan);
            }
        } else {
            sb.append(bacaTeks("Masukkan teks: "));
        }
        String teks = sb.toString();
        if (teks.isEmpty()) { System.out.println("Teks kosong."); return; }
        System.out.println("\nTeks (" + teks.length() + " karakter):\n" + teks);

        LinkedHashMap<Character, Integer> frek = new LinkedHashMap<>();
        for (char c : teks.toCharArray()) frek.merge(c, 1, Integer::sum);

        ArrayList<HNode> antrean = new ArrayList<>();
        for (Map.Entry<Character, Integer> e : frek.entrySet()) {
            HNode h = new HNode();
            h.ch = e.getKey();
            h.freq = e.getValue();
            antrean.add(h);
        }
        System.out.println("\nProses pembentukan pohon Huffman:");
        int langkah = 0;
        while (antrean.size() > 1) {
            int i1 = indeksMin(antrean, -1);
            int i2 = indeksMin(antrean, i1);
            HNode a = antrean.get(i1), b = antrean.get(i2);
            HNode induk = new HNode();
            induk.freq = a.freq + b.freq;
            induk.kiri = a;
            induk.kanan = b;
            langkah++;
            System.out.printf("Langkah %2d: gabung %s(%d) + %s(%d) = %d%n", langkah,
                    a.daun() ? "'" + namaChar(a.ch) + "'" : "*", a.freq,
                    b.daun() ? "'" + namaChar(b.ch) + "'" : "*", b.freq, induk.freq);
            antrean.remove(Math.max(i1, i2));
            antrean.remove(Math.min(i1, i2));
            antrean.add(induk);
        }
        HNode akar = antrean.get(0);

        LinkedHashMap<Character, String> kode = new LinkedHashMap<>();
        buatKode(akar, "", kode);

        System.out.println("\nTabel kode Huffman:");
        System.out.println("+-----------+-------+------------------+");
        System.out.printf("| %-9s | %-5s | %-16s |%n", "Karakter", "Frek", "Kode");
        System.out.println("+-----------+-------+------------------+");
        for (Map.Entry<Character, String> e : kode.entrySet()) {
            System.out.printf("| %-9s | %5d | %-16s |%n", namaChar(e.getKey()), frek.get(e.getKey()), e.getValue());
        }
        System.out.println("+-----------+-------+------------------+");

        StringBuilder enc = new StringBuilder();
        for (char c : teks.toCharArray()) enc.append(kode.get(c));
        String bits = enc.toString();
        String tampil = bits.length() > 200 ? bits.substring(0, 200) + "..." : bits;
        System.out.println("\nHasil encoding:\n" + tampil);

        StringBuilder dec = new StringBuilder();
        if (akar.daun()) {
            for (int i = 0; i < bits.length(); i++) dec.append(akar.ch);
        } else {
            HNode cur = akar;
            for (int i = 0; i < bits.length(); i++) {
                cur = bits.charAt(i) == '0' ? cur.kiri : cur.kanan;
                if (cur.daun()) { dec.append(cur.ch); cur = akar; }
            }
        }
        int bitAsli = teks.length() * 8;
        System.out.println("\nHasil decoding sama dengan teks asli? " + (dec.toString().equals(teks) ? "YA" : "TIDAK"));
        System.out.println("Ukuran asli (ASCII 8 bit) : " + bitAsli + " bit");
        System.out.println("Ukuran Huffman            : " + bits.length() + " bit");
        System.out.printf("Penghematan               : %.2f%%%n", 100.0 * (bitAsli - bits.length()) / bitAsli);
    }

    // =====================================================================
    //  6. GRAPH (Dijkstra) - Jaringan Layanan Home-Visit Malang Raya
    // =====================================================================
    static final int INF = 1_000_000;
    static String[] lokasi = {
        "Dinoyo", "Tlogomas", "Suhat", "Ijen", "Blimbing",
        "Sawojajar", "Sukun", "Batu", "Singosari", "Kepanjen"
    };
    static int[][] graf = new int[lokasi.length][lokasi.length]; // jarak (km), 0 = tidak langsung terhubung

    static void jalan(int a, int b, int km) { graf[a][b] = km; graf[b][a] = km; }

    static void bangunGraf() {
        jalan(0, 1, 3);  jalan(0, 2, 4);  jalan(0, 3, 5);
        jalan(1, 7, 13); jalan(1, 2, 5);
        jalan(2, 4, 4);  jalan(2, 3, 4);
        jalan(3, 6, 4);  jalan(3, 5, 6);
        jalan(4, 5, 5);  jalan(4, 8, 9);
        jalan(5, 6, 7);  jalan(5, 8, 12);
        jalan(6, 9, 17);
        jalan(7, 8, 16);
        jalan(8, 9, 26);
    }

    static void dijkstra(int src, int[] dist, int[] prev) {
        int n = lokasi.length;
        boolean[] visited = new boolean[n];
        for (int i = 0; i < n; i++) { dist[i] = INF; prev[i] = -1; }
        dist[src] = 0;
        for (int i = 0; i < n; i++) {
            int u = -1;
            for (int j = 0; j < n; j++) {
                if (!visited[j] && (u == -1 || dist[j] < dist[u])) u = j;
            }
            if (u == -1 || dist[u] == INF) break;
            visited[u] = true;
            for (int v = 0; v < n; v++) {
                if (graf[u][v] > 0 && dist[u] + graf[u][v] < dist[v]) {
                    dist[v] = dist[u] + graf[u][v];
                    prev[v] = u;
                }
            }
        }
    }

    static int[][] hitungSemuaJarak() {
        int n = lokasi.length;
        int[][] d = new int[n][n];
        int[] prev = new int[n];
        for (int i = 0; i < n; i++) dijkstra(i, d[i], prev);
        return d;
    }

    static String susunRute(int[] prev, int tujuan) {
        if (prev[tujuan] == -1) return lokasi[tujuan];
        return susunRute(prev, prev[tujuan]) + " -> " + lokasi[tujuan];
    }

    static void cetakDaftarLokasi() {
        System.out.println("\nDaftar wilayah layanan:");
        for (int i = 0; i < lokasi.length; i++) {
            System.out.printf("  [%d] %s%s%n", i, lokasi[i], i == 0 ? " (Klinik Pusat VetCare)" : "");
        }
    }

    static void menuGraph() {
        System.out.println("\n=== GRAPH WILAYAH HOME-VISIT (Dijkstra) ===");
        System.out.println("1. Tampilkan daftar jalan (adjacency list)");
        System.out.println("2. Rute terpendek asal -> tujuan");
        System.out.println("3. Jarak terpendek dari Klinik Pusat ke semua wilayah");
        int p = bacaInt("Pilih: ", 1, 3);
        int n = lokasi.length;
        if (p == 1) {
            for (int i = 0; i < n; i++) {
                StringBuilder sb = new StringBuilder();
                for (int j = 0; j < n; j++) {
                    if (graf[i][j] > 0) sb.append(lokasi[j]).append("(").append(graf[i][j]).append(" km)  ");
                }
                System.out.printf("%-11s : %s%n", lokasi[i], sb);
            }
        } else if (p == 2) {
            cetakDaftarLokasi();
            int a = bacaInt("Nomor wilayah asal   : ", 0, n - 1);
            int b = bacaInt("Nomor wilayah tujuan : ", 0, n - 1);
            int[] dist = new int[n], prev = new int[n];
            dijkstra(a, dist, prev);
            System.out.println("\nRute terpendek : " + susunRute(prev, b));
            System.out.println("Jarak total    : " + dist[b] + " km");
        } else {
            int[] dist = new int[n], prev = new int[n];
            dijkstra(0, dist, prev);
            System.out.printf("%n%-11s %-8s %s%n", "Tujuan", "Jarak", "Rute");
            for (int i = 1; i < n; i++) {
                System.out.printf("%-11s %-8s %s%n", lokasi[i], dist[i] + " km", susunRute(prev, i));
            }
        }
    }

    // =====================================================================
    //  MENU UTAMA
    // =====================================================================
    public static void main(String[] args) {
        bangunGraf();
        bangunBST();
        while (true) {
            System.out.println("\n==================================================");
            System.out.println("      SISTEM KLINIK & PET SHOP (VET STORE)");
            System.out.println("==================================================");
            System.out.println("1. Tampilkan Katalog Produk & Obat");
            System.out.println("2. Sorting");
            System.out.println("3. Searching");
            System.out.println("4. Binary Search Tree (BST)");
            System.out.println("5. Greedy (Restock Anggaran & Rute Home-Visit)");
            System.out.println("6. Huffman Coding");
            System.out.println("7. Graph (Rute Terpendek Malang Raya)");
            System.out.println("0. Keluar");
            int pilih = bacaInt("Pilih menu: ", 0, 7);
            switch (pilih) {
                case 1: System.out.println(); cetakTabel(data); break;
                case 2: menuSorting(); break;
                case 3: menuSearching(); break;
                case 4: menuBST(); break;
                case 5: menuGreedy(); break;
                case 6: menuHuffman(); break;
                case 7: menuGraph(); break;
                default:
                    System.out.println("Terima kasih!");
                    return;
            }
        }
    }
}
