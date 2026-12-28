# DeX Commander (`com.morganizerr.dexcommander`)

Dual-pane File & Archive Manager ala Windows Explorer / Total Commander untuk **Samsung DeX** (dioptimalkan untuk Galaxy S9+ Android 10 / API 29, No Root).

## Fitur Utama
- **Dual-Pane Independent (Panel A & Panel B)** dengan breadcrumb bar, quick bookmarks, pin folder custom, filter pencarian, dan kolom sortable (`Name`, `Type`, `Size`, `Modified`).
- **Arsip ZIP Lengkap**:
  - **Browse isi `.zip` langsung** di dalam panel tanpa ekstrak.
  - **Compress (ZIP)** multi-select file/folder rekursif.
  - **Extract** ke panel sebelah atau folder saat ini dengan proteksi **Zip Slip**.
- **Preview Inspector (F3)**: preview gambar downsampled, teks/kode (hingga 64 KB), daftar isi ZIP & rasio kompresi, metadata byte, dan tombol Open With (`FileProvider`).
- **Operasi File & Progress Bar**: Copy, Cut, Paste, `Copy → (F5)`, `Move → (F6)`, New Folder `(F7)`, Rename `(F2)`, Delete `(Del)`, auto-rename konflik.
- **Pintasan Keyboard DeX**: `Tab`, `↑/↓`, `Enter`, `Backspace`, `Ctrl+A/C/X/V/R`, `F2`, `F3`, `F5`, `F6`, `F7`, `Delete`.
- **GitHub Actions CI**: otomatis menjalankan `testDebugUnitTest`, `assembleDebug`, dan mengunggah artefak `dex-commander-debug-apk`.
