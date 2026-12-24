# VetCare Malang — Vet Store GUI (Java Swing)

Antarmuka grafis desktop (Java Swing) untuk proyek **Sistem Manajemen Klinik & Pet Shop Hewan (Vet Store)** — mata kuliah Algoritma dan Pemrograman (Informatika UMM).

## Struktur Folder

```text
vet-store-gui/
├── src/
│   ├── SistemVetStore.java   # Model data & algoritma inti
│   └── VetStoreGUI.java      # Antarmuka grafis Java Swing (7 tab)
├── screenshots/
│   ├── 01_katalog.png
│   ├── 02_sorting.png
│   ├── 03_searching.png
│   ├── 04_bst.png
│   ├── 05_greedy.png
│   ├── 06_huffman.png
│   └── 07_graph.png
├── .gitignore
└── README.md
```

## Cara Menjalankan

Pastikan **JDK 11+** sudah terpasang.

```bash
# 1. Kompilasi ke folder out/
javac -d out -encoding UTF-8 src/SistemVetStore.java src/VetStoreGUI.java

# 2. Jalankan aplikasi GUI
java -cp out VetStoreGUI
```

Untuk meregenerasi ketujuh screenshot tab secara otomatis:

```bash
java -cp out VetStoreGUI --screenshots
```

## Pratinjau Antarmuka

| Tab | Pratinjau |
|---|---|
| 1. Katalog | ![Katalog](screenshots/01_katalog.png) |
| 2. Sorting | ![Sorting](screenshots/02_sorting.png) |
| 3. Searching | ![Searching](screenshots/03_searching.png) |
| 4. BST (Visual Pohon) | ![BST](screenshots/04_bst.png) |
| 5. Greedy | ![Greedy](screenshots/05_greedy.png) |
| 6. Huffman | ![Huffman](screenshots/06_huffman.png) |
| 7. Graph Malang Raya (Dijkstra) | ![Graph](screenshots/07_graph.png) |
