# Aplikasi Pencatatan Warteg

Aplikasi desktop Java 17 (Swing + SQLite) untuk mencatat utang pelanggan, pemasukan, pengeluaran,
dan stok barang warteg, sesuai Laporan Proyek PBO, SRS, dan SDS Kelompok 5 TMJ 3A.

## Cara menjalankan

Butuh **Java 17** dan **Maven** (atau buka folder ini di IntelliJ / NetBeans sebagai project Maven).

```bash
mvn package                          # compile + buat jar
java -jar target/warteg-app-1.0.jar  # jalankan aplikasi
```

Dari IDE: jalankan class `com.warteg.Main`.

- **PIN awal: `1234`** (cara mengganti PIN belum ditentukan di laporan, TBD-1).
- Database `warteg.db` dibuat otomatis di folder tempat aplikasi dijalankan.

## Struktur folder

```
src/main/java/com/warteg/
├── Main.java          → titik awal: siapkan database, susun service, buka form login
├── model/             → class data (Customer, Debt, Transaction, Item, ...)
├── dao/               → akses database SQLite lewat JDBC
├── service/           → logika bisnis (sesuai pseudocode di laporan)
├── view/              → tampilan Java Swing
├── exception/         → AppException: kesalahan yang pesannya ditampilkan ke pengguna
└── util/              → Rupiah: format angka ke "Rp50.000"
```

Aturan lapisan (SDS 2.1): **View → Service → DAO → SQLite**. View tidak pernah menulis SQL.

## Nama class: laporan → kode

| Di laporan | Di kode | Lapisan |
|---|---|---|
| Pengguna | `User` | model |
| Pelanggan | `Customer` | model |
| Utang | `Debt` | model |
| Pembayaran | `Payment` | model |
| Transaksi (abstract) | `Transaction` | model |
| Pemasukan / Pengeluaran | `Income` / `Expense` | model |
| Barang | `Item` | model |
| MutasiStok | `StockMovement` | model |
| StatusUtang | `DebtStatus` (`BELUM_LUNAS`, `LUNAS`) | model |
| JenisMutasi | `MovementType` (`MASUK`, `KELUAR`) | model |
| LaporanMingguan | `WeeklyReport` | model |
| Repository&lt;T&gt; | `Repository<T>` | dao |
| DatabaseConnection | `DatabaseConnection` | dao |
| PenggunaDAO, PelangganDAO, UtangDAO, TransaksiDAO, BarangDAO | `UserDao`, `CustomerDao`, `DebtDao`, `TransactionDao`, `ItemDao` | dao |
| LoginService, UtangService, StokService, LaporanService | `LoginService`, `DebtService`, `StockService`, `ReportService` | service |
| Modul transaksi (catatPemasukan / catatPengeluaran) | `TransactionService` (`recordIncome` / `recordExpense`) | service |
| FormLogin, MenuUtama, FormUtang, FormTransaksi, FormStok, FormLaporan | `LoginForm`, `MainMenu`, `DebtForm`, `TransactionForm`, `StockForm`, `ReportForm` | view |

Nama tabel dan kolom database tetap sama dengan ERD di laporan (`pelanggan`, `utang`, `mutasi_stok`, ...).

## Fitur → tempat di kode

| Fitur (prioritas) | Method utama |
|---|---|
| Login dengan PIN (Should) | `LoginService.login()`, `User.checkPin()` |
| Pengingat jatuh tempo (Should) | `Debt.isDue()` (isJatuhTempo), `DebtService.getDueDebts()`, dipanggil di `LoginForm` |
| Catat utang (Must) | `DebtService.recordDebt()` |
| Pembayaran utang, terlama dulu + kembalian (Must) | `DebtService.payDebt()`, `Debt.pay()` |
| Daftar utang (Must) | `DebtService.getDebtors()` |
| Pemasukan & pengeluaran (Must) | `TransactionService.recordIncome()` / `recordExpense()` |
| Stok masuk / keluar (Must) | `StockService.manageStock()` |
| Peringatan stok menipis (Should) | `Item.isLowStock()` |
| Daftar belanja (Could) | `StockService.getShoppingList()` |
| Laporan 7 hari terakhir (Should) | `ReportService.createWeeklyReport()` |
| Ekspor PDF (Could) | `ReportService.exportPdf()` |

## Konsep PBO

| Konsep | Contoh di kode |
|---|---|
| Class & object | `Customer`, `Debt`, `Item`, `Transaction` |
| Enkapsulasi | atribut `private` + getter; `User.checkPin()` menyembunyikan hash PIN |
| Pewarisan | `Income` dan `Expense` mewarisi `Transaction` |
| Polimorfisme | `cashEffect()`: `+nominal` di `Income`, `-nominal` di `Expense`; dipakai di `ReportService` |
| Abstraksi | abstract class `Transaction`, interface `Repository<T>` |
| Enum | `DebtStatus`, `MovementType` |
| Exception handling | `AppException`; semua tombol lewat `FormUtils.button()` agar error tampil sebagai pesan |
| JDBC | semua class di paket `dao` (memakai `PreparedStatement`) |
| Commit / rollback | `DebtService.payDebt()`, `StockService` (lewat `DatabaseConnection`) |
