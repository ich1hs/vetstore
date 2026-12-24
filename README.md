# VetCare Malang — Sistem Manajemen Klinik & Pet Shop Hewan (Vet Store)

Proyek mata kuliah **Algoritma dan Pemrograman** — Program Studi Informatika, Fakultas Teknik, Universitas Muhammadiyah Malang (UMM).

Aplikasi desktop **Java Swing GUI** (beserta mode konsol CLI) yang menyimulasikan operasional **Klinik & Pet Shop Hewan (Vet Store)** di Dinoyo, Malang, dengan enam kelompok algoritma dan struktur data inti yang diimplementasikan secara mandiri—dilengkapi visualisasi interaktif **pohon BST** dan **peta graf Malang Raya**.

---

## Ringkasan Data Simulasi

| Komponen | Deskripsi |
|---|---|
| **Katalog Produk** | **24 produk & obat hewan** dalam 6 kategori (*Pakan*, *Obat*, *Vaksin*, *Grooming*, *Perawatan*, *Aksesori*) untuk target *Kucing*, *Anjing*, atau *Semua*. Urutan awal array disusun acak (kode `2001`–`2024`). |
| **Atribut Produk** | Kode unik, nama produk, kategori, target hewan, harga modal (Rp), harga jual (Rp), profit per unit, dan stok. |
| **Jaringan *Home-Visit*** | **10 wilayah layanan di Malang Raya** (*Dinoyo* sebagai Klinik Pusat, *Tlogomas*, *Suhat*, *Ijen*, *Blimbing*, *Sawojajar*, *Sukun*, *Batu*, *Singosari*, *Kepanjen*) dengan **16 ruas jalan dua arah** (jarak perkiraan simulasi). |

---

## Struktur Repositori

```text
vet-store-gui/
├── src/
│   ├── SistemVetStore.java   # Model data, algoritma inti, dan antarmuka konsol (CLI)
│   └── VetStoreGUI.java      # Antarmuka grafis Java Swing (7 tab + visualisasi BST & Graph)
├── screenshots/
│   ├── 01_katalog.png        # Tab 1: Katalog 24 produk & obat
│   ├── 02_sorting.png        # Tab 2: Perbandingan 4 algoritma sorting
│   ├── 03_searching.png      # Tab 3: Sequential & Binary Search
│   ├── 04_bst.png            # Tab 4: Visualisasi pohon BST, search, inorder, pred/succ
│   ├── 05_greedy.png         # Tab 5: Greedy restock & rute home-visit
│   ├── 06_huffman.png        # Tab 6: Huffman encoding, decoding & rasio kompresi
│   └── 07_graph.png          # Tab 7: Peta graf Malang Raya & rute terpendek Dijkstra
├── .gitignore
└── README.md
```

---

## Cara Menjalankan Program

Pastikan **Java Development Kit (JDK 11+)** sudah terpasang di perangkat Anda.

```bash
# 1. Kompilasi seluruh kode sumber ke folder out/
javac -d out -encoding UTF-8 src/SistemVetStore.java src/VetStoreGUI.java

# 2. Jalankan antarmuka grafis (GUI - rekomendasi utama)
java -cp out VetStoreGUI
```

Opsi tambahan:

```bash
# Jalankan mode konsol (CLI)
java -cp out SistemVetStore

# Regenerasi otomatis ketujuh screenshot tab GUI ke folder screenshots_vet_gui/
java -cp out VetStoreGUI --screenshots
```

---

## Panduan Konsep Algoritma (Ringkasan Tim & Presentasi)

Bagian ini merangkum konsep algoritma di balik program tanpa membahas detail sintaks kode, sehingga seluruh anggota tim dan pembaca dapat memahami alur berpikir setiap modul dengan cepat.

### 1. Sorting (Pengurutan Katalog Produk)
Menyusun daftar produk acak menjadi terurut (naik/turun) berdasarkan enam kriteria (*kode, nama, harga jual, stok, profit per unit, rasio profit/modal*). Seluruh algoritma ditulis manual tanpa fungsi sorting bawaan Java:

| Algoritma | Cara Kerja Singkat | Kompleksitas | Perbandingan (Harga Jual Naik, $n = 24$) |
|---|---|---|---|
| **Bubble Sort** | Membandingkan dua elemen bersebelahan dan menukarnya jika salah urut berulang kali | $O(n^2)$ | 276 |
| **Selection Sort** | Memilih elemen terkecil/terbesar dari sisa daftar lalu menempatkannya di depan | $O(n^2)$ | 276 |
| **Insertion Sort** | Menyisipkan elemen satu per satu ke posisi tepat pada bagian yang sudah terurut | $O(n^2)$ | 201 |
| **Merge Sort** | *Divide and Conquer* — memecah array menjadi dua secara rekursif lalu menggabungkannya terurut | $O(n \log n)$ | **85 (paling efisien)** |

### 2. Searching (Pencarian Produk & Obat)
- **Sequential Search ($O(n)$):** Memeriksa katalog satu per satu dari awal hingga akhir. Cocok untuk data acak dan pencarian potongan nama (*case-insensitive*), misalnya kata kunci `"vaksin"` menemukan 3 produk (`2017`, `2004`, `2022`).
- **Binary Search ($O(\log n)$):** Memeriksa elemen tengah dan membuang separuh rentang di tiap langkah. Karena mensyaratkan data terurut, program menyalin katalog dan mengurutkannya menurut kode dengan **Merge Sort** terlebih dahulu. Pada 24 produk, pencarian kode `2007` (*Gunting Kuku Hewan*) butuh **4 langkah**, sedangkan memastikan kode `9999` tidak ada butuh **5 langkah**.

### 3. Binary Search Tree / BST (Pohon Pencarian Biner)
Setiap simpul menyimpan produk berdasarkan kunci kode (`2001`–`2024`): kode lebih kecil masuk ke cabang **kiri**, kode lebih besar ke cabang **kanan**. Pada GUI, pohon digambar secara visual beserta sorotan jalur pencarian dan simpul target.
- **Search:** Dimulai dari akar (`2015`); contoh pencarian `2014` (*Shampo Anti Kutu 250 ml*) melalui jalur `2015 → 2003 → 2008 → 2012 → 2014`.
- **Inorder Traversal:** Menelusuri urutan **Kiri → Akar → Kanan** sehingga katalog otomatis terurut dari `2001` hingga `2024`.
- **Predecessor & Successor:** Mencari tetangga kode tepat di bawah dan di atas nilai masukan (untuk `2010`: predecessor `2009`, successor `2011`; kasus batas: `2001` tanpa predecessor, `2024` tanpa successor).

### 4. Greedy Algorithm (Algoritma Rakus)
Memilih keputusan yang tampak paling menguntungkan pada setiap langkah lokal:
1. **Optimasi Restock Produk (Anggaran Terbatas):** Mengurutkan produk berdasarkan rasio profit/modal tertinggi (*Kalung Lonceng Kucing* 108,3%, *Infus RL Hewan 500 ml* 94,4%, *Gunting Kuku Hewan* 90,0%, dst.) lalu membeli unit utuh sebanyak mungkin. Pada anggaran **Rp1.000.000** (maks. 10 unit/produk), terbeli **53 unit** (6 produk) dengan modal **Rp984.000** (sisa Rp16.000) dan estimasi profit **Rp876.000**.
2. **Rute *Home-Visit* Dokter Hewan (*Nearest Neighbor*):** Dari Klinik Pusat Dinoyo, selalu memilih wilayah pasien terdekat berikutnya hingga kembali ke Dinoyo (total jarak **121 km** untuk seluruh 9 wilayah tujuan).

> **Catatan Evaluasi:** Greedy cepat dan praktis, tetapi tidak selalu menjamin solusi optimal global untuk pembelian unit utuh (*0/1 knapsack*) maupun rute keliling (*TSP*).

### 5. Huffman Coding (Kompresi Data Katalog)
Memperkecil ukuran teks katalog secara *lossless* dengan memberi kode biner pendek untuk karakter berfrekuensi tinggi dan kode panjang untuk karakter jarang muncul:
1. Hitung frekuensi karakter → 2. Bentuk pohon Huffman dari dua simpul terkecil → 3. Bangkitkan kode (kiri `0`, kanan `1`) & *encoding* → 4. Verifikasi *decoding* (cocok 100%).

| Data Uji | Ukuran Awal (8 bit/karakter) | Ukuran Huffman | Penghematan |
|---|---|---|---|
| Nama 24 produk | 3984 bit | 2402 bit | **39,71%** |
| Gabungan kategori–hewan | 2680 bit | 1461 bit | **45,49%** |
| Teks uji `"aabbbc"` | 48 bit | 9 bit | **81,25%** |

### 6. Graph & Algoritma Dijkstra (Jaringan Wilayah Malang Raya)
Memodelkan **10 wilayah** sebagai simpul (*vertex*) dan **16 ruas jalan berbobot (km)** sebagai matriks ketetanggaan $10 \times 10$. Pada GUI, lintasan terpendek disorot langsung di peta graf Malang Raya:
- **Batu → Kepanjen:** `Batu → Singosari (16 km) → Kepanjen (26 km)` = **42 km**
- **Dinoyo → Kepanjen:** `Dinoyo → Ijen → Sukun → Kepanjen` = **26 km**

---

## Pratinjau Antarmuka (Java Swing GUI)

| Tab | Tangkapan Layar |
|---|---|
| 1. Katalog 24 Produk | ![Katalog](screenshots/01_katalog.png) |
| 2. Perbandingan Sorting | ![Sorting](screenshots/02_sorting.png) |
| 3. Sequential & Binary Search | ![Searching](screenshots/03_searching.png) |
| 4. Binary Search Tree (Visual Pohon) | ![BST](screenshots/04_bst.png) |
| 5. Greedy Restock & Home-Visit | ![Greedy](screenshots/05_greedy.png) |
| 6. Huffman Coding | ![Huffman](screenshots/06_huffman.png) |
| 7. Graph Malang Raya (Dijkstra) | ![Graph](screenshots/07_graph.png) |

---

## Pembagian Presentasi Video (3 Anggota, ±8–12 Menit)

| Anggota | Materi yang Dibawakan |
|---|---|
| **Anggota 1** | Pembukaan, Gambaran Data Vet Store (Tab Katalog), Demo **Sorting** (harga jual naik) & **Searching** (`"vaksin"`, `2007`, `9999`) |
| **Anggota 2** | Demo **BST** (visual pohon, search `2014`, inorder, predecessor/successor `2010`) & **Greedy** (restock `1000000` maks. `10`, rute semua wilayah) |
| **Anggota 3** | Demo **Huffman Coding** (`"aabbbc"` & kategori–hewan), **Graph Dijkstra** (Batu → Kepanjen & jarak dari Dinoyo), Penutup |
