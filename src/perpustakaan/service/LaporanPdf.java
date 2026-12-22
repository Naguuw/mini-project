package perpustakaan.service;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import java.awt.Color;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.time.LocalDate;
import java.util.List;

import perpustakaan.model.laporan.RekapAnggota;
import perpustakaan.model.peminjaman.DetailPeminjaman;
import perpustakaan.model.peminjaman.Peminjaman;
import perpustakaan.model.peminjaman.StatusPeminjaman;
import perpustakaan.util.FormatData;

public final class LaporanPdf {
    private static final Color BIRU_TUA = new Color(0x1F, 0x3A, 0x5F);
    private static final Color BIRU_LEMBUT = new Color(0xE8, 0xF0, 0xFA);
    private static final Color GARIS = new Color(0xC8, 0xD8, 0xEA);
    private static final Font FONT_JUDUL = new Font(Font.HELVETICA, 16, Font.BOLD, BIRU_TUA);
    private static final Font FONT_SUB_JUDUL = new Font(Font.HELVETICA, 9, Font.NORMAL, Color.DARK_GRAY);
    private static final Font FONT_LABEL = new Font(Font.HELVETICA, 9, Font.BOLD, BIRU_TUA);
    private static final Font FONT_ISI = new Font(Font.HELVETICA, 9, Font.NORMAL, Color.BLACK);
    private static final Font FONT_KEPALA = new Font(Font.HELVETICA, 9, Font.BOLD, BIRU_TUA);
    private static final Font FONT_TEBAL = new Font(Font.HELVETICA, 10, Font.BOLD, Color.BLACK);

    private LaporanPdf() {
    }

    public static void tulisBukti(File file, Peminjaman peminjaman) throws IOException {
        if (file == null) {
            throw new IllegalArgumentException("Lokasi file PDF wajib diisi.");
        }
        if (peminjaman == null) {
            throw new IllegalArgumentException("Data peminjaman wajib diisi.");
        }
        tulisPdf(file, document -> tulisIsiBukti(document, peminjaman));
    }

    public static void tulisRekap(File file, LocalDate awal, LocalDate akhir, List<RekapAnggota> rekap)
            throws IOException {
        if (file == null) {
            throw new IllegalArgumentException("Lokasi file PDF wajib diisi.");
        }
        if (awal == null || akhir == null) {
            throw new IllegalArgumentException("Periode rekap wajib diisi.");
        }
        if (rekap == null) {
            throw new IllegalArgumentException("Data rekap wajib diisi.");
        }
        tulisPdf(file, document -> tulisIsiRekap(document, awal, akhir, rekap));
    }

    private static void tulisPdf(File file, PengisiDokumen pengisi) throws IOException {
        Document document = new Document(PageSize.A4, 36, 36, 40, 40);
        try (OutputStream out = new FileOutputStream(file)) {
            try {
                PdfWriter.getInstance(document, out);
                document.open();
                pengisi.isi(document);
            } catch (DocumentException e) {
                throw new IOException("Gagal menyusun PDF: " + e.getMessage(), e);
            } finally {
                if (document.isOpen()) {
                    document.close();
                }
            }
        }
    }

    private static void tulisIsiBukti(Document document, Peminjaman peminjaman) throws DocumentException {
        Paragraph judul = new Paragraph("BUKTI PEMINJAMAN", FONT_JUDUL);
        judul.setAlignment(Element.ALIGN_CENTER);
        document.add(judul);

        Paragraph subJudul = new Paragraph("Perpustakaan Program Studi", FONT_SUB_JUDUL);
        subJudul.setAlignment(Element.ALIGN_CENTER);
        subJudul.setSpacingAfter(14f);
        document.add(subJudul);

        PdfPTable info = new PdfPTable(new float[]{1.5f, 4.5f});
        info.setWidthPercentage(100);
        info.setSpacingAfter(12f);
        tambahBarisInfo(info, "Nomor Peminjaman", peminjaman.getNoPeminjaman());
        tambahBarisInfo(info, "Tanggal Pinjam", FormatData.tanggal(peminjaman.getTanggal()));
        tambahBarisInfo(info, "Anggota", peminjaman.getAnggota().getNama()
                + " (" + peminjaman.getAnggota().getJenis() + ")");
        tambahBarisInfo(info, "Petugas", peminjaman.getPetugas().getNama());
        tambahBarisInfo(info, "Jatuh Tempo", FormatData.tanggal(InfoPeminjaman.jatuhTempo(peminjaman)));
        tambahBarisInfo(info, "Status", peminjaman.getStatus() == StatusPeminjaman.DIKEMBALIKAN
                ? "Dikembalikan" : "Dipinjam");
        document.add(info);

        PdfPTable tabel = new PdfPTable(new float[]{0.6f, 1.3f, 3.6f, 0.9f, 1.5f, 1.4f});
        tabel.setWidthPercentage(100);
        tabel.setHeaderRows(1);
        tabel.setSpacingAfter(8f);
        tambahKepala(tabel, "No", "Kode", "Judul Koleksi", "Jumlah", "Tgl Kembali", "Denda");

        int nomor = 1;
        for (DetailPeminjaman detail : peminjaman.getDaftarDetail()) {
            tambahSel(tabel, String.valueOf(nomor++), Element.ALIGN_CENTER, false);
            tambahSel(tabel, detail.getKoleksi().getKode(), Element.ALIGN_LEFT, false);
            tambahSel(tabel, detail.getKoleksi().getNama(), Element.ALIGN_LEFT, false);
            tambahSel(tabel, String.valueOf(detail.getJumlah()), Element.ALIGN_CENTER, false);
            tambahSel(tabel, FormatData.tanggal(detail.getTglKembali()), Element.ALIGN_CENTER, false);
            tambahSel(tabel, FormatData.rupiah(detail.getDenda()), Element.ALIGN_RIGHT, true);
        }
        document.add(tabel);

        Paragraph total = new Paragraph(
                "Total Denda: " + FormatData.rupiah(LaporanService.totalDendaTersimpan(peminjaman)), FONT_TEBAL);
        total.setAlignment(Element.ALIGN_RIGHT);
        document.add(total);

        Paragraph catatan = new Paragraph("Dicetak pada " + FormatData.tanggal(LocalDate.now()), FONT_SUB_JUDUL);
        catatan.setSpacingBefore(16f);
        document.add(catatan);
    }

    private static void tulisIsiRekap(Document document, LocalDate awal, LocalDate akhir, List<RekapAnggota> rekap)
            throws DocumentException {
        Paragraph judul = new Paragraph("REKAP PEMINJAMAN PER PERIODE", FONT_JUDUL);
        judul.setAlignment(Element.ALIGN_CENTER);
        document.add(judul);

        Paragraph subJudul = new Paragraph("Perpustakaan Program Studi", FONT_SUB_JUDUL);
        subJudul.setAlignment(Element.ALIGN_CENTER);
        subJudul.setSpacingAfter(10f);
        document.add(subJudul);

        Paragraph periode = new Paragraph(
                "Periode: " + FormatData.tanggal(awal) + " s.d. " + FormatData.tanggal(akhir), FONT_LABEL);
        periode.setSpacingAfter(12f);
        document.add(periode);

        PdfPTable tabel = new PdfPTable(new float[]{0.6f, 2.8f, 1.0f, 1.1f, 1.0f, 1.3f});
        tabel.setWidthPercentage(100);
        tabel.setHeaderRows(1);
        tabel.setSpacingAfter(8f);
        tambahKepala(tabel, "No", "Nama Anggota", "Jenis", "Transaksi", "Koleksi", "Total Denda");

        int nomor = 1;
        for (RekapAnggota baris : rekap) {
            tambahSel(tabel, String.valueOf(nomor++), Element.ALIGN_CENTER, false);
            tambahSel(tabel, baris.getNama(), Element.ALIGN_LEFT, false);
            tambahSel(tabel, baris.getJenis(), Element.ALIGN_LEFT, false);
            tambahSel(tabel, String.valueOf(baris.getJumlahTransaksi()), Element.ALIGN_CENTER, false);
            tambahSel(tabel, String.valueOf(baris.getTotalKoleksi()), Element.ALIGN_CENTER, false);
            tambahSel(tabel, FormatData.rupiah(baris.getTotalDenda()), Element.ALIGN_RIGHT, true);
        }
        document.add(tabel);

        Paragraph total = new Paragraph(
                "Total: " + LaporanService.totalTransaksi(rekap) + " transaksi, "
                        + LaporanService.totalKoleksi(rekap) + " koleksi, "
                        + FormatData.rupiah(LaporanService.totalDenda(rekap)),
                FONT_TEBAL);
        total.setAlignment(Element.ALIGN_RIGHT);
        document.add(total);

        Paragraph catatan = new Paragraph("Dicetak pada " + FormatData.tanggal(LocalDate.now()), FONT_SUB_JUDUL);
        catatan.setSpacingBefore(16f);
        document.add(catatan);
    }

    private static void tambahBarisInfo(PdfPTable tabel, String label, String nilai) {
        PdfPCell selLabel = new PdfPCell(new Phrase(label, FONT_LABEL));
        selLabel.setBackgroundColor(BIRU_LEMBUT);
        selLabel.setBorderColor(GARIS);
        selLabel.setPadding(6f);
        tabel.addCell(selLabel);

        PdfPCell selNilai = new PdfPCell(new Phrase(nilai == null ? "-" : nilai, FONT_ISI));
        selNilai.setBorderColor(GARIS);
        selNilai.setPadding(6f);
        tabel.addCell(selNilai);
    }

    private static void tambahKepala(PdfPTable tabel, String... judul) {
        for (String teks : judul) {
            PdfPCell sel = new PdfPCell(new Phrase(teks, FONT_KEPALA));
            sel.setBackgroundColor(BIRU_LEMBUT);
            sel.setBorderColor(GARIS);
            sel.setPadding(6f);
            sel.setHorizontalAlignment(Element.ALIGN_CENTER);
            sel.setVerticalAlignment(Element.ALIGN_MIDDLE);
            tabel.addCell(sel);
        }
    }

    private static void tambahSel(PdfPTable tabel, String teks, int perataan, boolean tebal) {
        Font font = tebal ? FONT_TEBAL : FONT_ISI;
        PdfPCell sel = new PdfPCell(new Phrase(teks == null ? "-" : teks, font));
        sel.setBorderColor(GARIS);
        sel.setPadding(5f);
        sel.setHorizontalAlignment(perataan);
        sel.setVerticalAlignment(Element.ALIGN_MIDDLE);
        tabel.addCell(sel);
    }

    @FunctionalInterface
    private interface PengisiDokumen {
        void isi(Document document) throws DocumentException;
    }
}
