import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Utilitas untuk mengekspor struk pesanan ke format dokumen PDF 1.4 standar.
 */
final class ReceiptPdfExporter {
    private ReceiptPdfExporter() {}

    static void exportWithChooser(Order order, JFrame frame) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Simpan Struk Pembelian (PDF)");
        chooser.setFileFilter(new FileNameExtensionFilter("Dokumen PDF (*.pdf)", "pdf"));
        chooser.setSelectedFile(new File("Struk-" + order.id + ".pdf"));
        if (chooser.showSaveDialog(frame) != JFileChooser.APPROVE_OPTION) return;

        File selected = chooser.getSelectedFile();
        if (!selected.getName().toLowerCase().endsWith(".pdf")) {
            selected = new File(selected.getParentFile(), selected.getName() + ".pdf");
        }
        if (selected.exists()) {
            int overwrite = JOptionPane.showConfirmDialog(frame,
                    "File \"" + selected.getName() + "\" sudah ada. Timpa file?",
                    "Konfirmasi Simpan", JOptionPane.YES_NO_OPTION);
            if (overwrite != JOptionPane.YES_OPTION) return;
        }
        try {
            writeOrderReceiptPdf(order, selected);
            BukaBukuApp.showNotificationToast(frame, "Struk PDF disimpan: " + selected.getName());
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(frame,
                    "Gagal menyimpan struk PDF:\n" + ex.getMessage(),
                    "Gagal Ekspor PDF", JOptionPane.ERROR_MESSAGE);
        }
    }

    static void writeOrderReceiptPdf(Order order, File outputFile) throws IOException {
        List<String[]> lines = new ArrayList<>();
        lines.add(new String[]{"B", "16", "BUKABUKU - STRUK PEMBELIAN"});
        lines.add(new String[]{"N", "10", "Toko Buku Online BukaBuku"});
        lines.add(new String[]{"LINE", "", ""});
        lines.add(new String[]{"B", "10", "No. Pesanan     : " + safePdfText(order.id)});
        lines.add(new String[]{"N", "10", "Tanggal         : " + safePdfText(order.date)});
        String customer = (order.customerName != null && !order.customerName.trim().isEmpty())
                ? order.customerName
                : (BukaBukuApp.currentUser != null ? BukaBukuApp.currentUser.fullName : "-");
        lines.add(new String[]{"N", "10", "Nama Pelanggan  : " + safePdfText(customer)});
        if (order.phone != null && !order.phone.trim().isEmpty()) {
            lines.add(new String[]{"N", "10", "No. Telepon     : " + safePdfText(order.phone)});
        }
        if (order.address != null && !order.address.trim().isEmpty()) {
            for (String addrLine : wrapText("Alamat          : " + safePdfText(order.address), 78)) {
                lines.add(new String[]{"N", "10", addrLine});
            }
        }
        if (order.paymentMethod != null && !order.paymentMethod.trim().isEmpty()) {
            lines.add(new String[]{"N", "10", "Pembayaran      : " + safePdfText(order.paymentMethod)});
        }
        lines.add(new String[]{"N", "10", "Status Pesanan  : " + safePdfText(order.status)});
        lines.add(new String[]{"LINE", "", ""});
        lines.add(new String[]{"B", "10", "RINCIAN PRODUK"});

        long itemsSubtotal = 0;
        for (CartItem item : order.items) {
            long lineSub = (long) item.book.price * item.qty;
            itemsSubtotal += lineSub;
            List<String> wrappedTitle = wrapText(safePdfText(item.book.title), 52);
            for (int i = 0; i < wrappedTitle.size(); i++) {
                lines.add(new String[]{"B", "10", (i == 0 ? "- " : "  ") + wrappedTitle.get(i)});
            }
            lines.add(new String[]{"N", "10", "  " + item.qty + " x " + BukaBukuApp.formatRupiah(item.book.price)
                    + "  =  " + BukaBukuApp.formatRupiah(lineSub)});
        }

        lines.add(new String[]{"LINE", "", ""});
        lines.add(new String[]{"N", "10", "Subtotal Produk : " + BukaBukuApp.formatRupiah(itemsSubtotal)});
        long ongkir = Math.max(0, order.total - itemsSubtotal);
        if (ongkir > 0) {
            lines.add(new String[]{"N", "10", "Ongkos Kirim    : " + BukaBukuApp.formatRupiah(ongkir)});
        }
        lines.add(new String[]{"B", "12", "TOTAL PEMBAYARAN: " + BukaBukuApp.formatRupiah(order.total)});
        lines.add(new String[]{"LINE", "", ""});
        lines.add(new String[]{"N", "9", "Terima kasih telah berbelanja di BukaBuku!"});

        List<StringBuilder> pageStreams = new ArrayList<>();
        StringBuilder currentStream = new StringBuilder();
        int y = 790;
        for (String[] entry : lines) {
            if (y < 60) {
                pageStreams.add(currentStream);
                currentStream = new StringBuilder();
                y = 790;
            }
            if ("LINE".equals(entry[0])) {
                currentStream.append(String.format("0.8 w 50 %d m 545 %d l S\n", y + 4, y + 4));
                y -= 14;
            } else {
                String fontRef = "B".equals(entry[0]) ? "/F2" : "/F1";
                int fontSize = Integer.parseInt(entry[1]);
                currentStream.append("BT ")
                        .append(fontRef).append(" ").append(fontSize).append(" Tf ")
                        .append("50 ").append(y).append(" Td ")
                        .append("(").append(escapePdfString(entry[2])).append(") Tj ET\n");
                y -= (fontSize >= 14 ? 20 : 15);
            }
        }
        pageStreams.add(currentStream);

        int pageCount = pageStreams.size();
        int totalObjects = 4 + pageCount * 2;
        List<byte[]> objects = new ArrayList<>();
        objects.add("<< /Type /Catalog /Pages 2 0 R >>".getBytes(StandardCharsets.ISO_8859_1));

        StringBuilder kids = new StringBuilder();
        for (int p = 0; p < pageCount; p++) {
            int pageObjNum = 5 + p * 2;
            if (p > 0) kids.append(" ");
            kids.append(pageObjNum).append(" 0 R");
        }
        objects.add(("<< /Type /Pages /Kids [ " + kids + " ] /Count " + pageCount + " >>")
                .getBytes(StandardCharsets.ISO_8859_1));
        objects.add("<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica /Encoding /WinAnsiEncoding >>"
                .getBytes(StandardCharsets.ISO_8859_1));
        objects.add("<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica-Bold /Encoding /WinAnsiEncoding >>"
                .getBytes(StandardCharsets.ISO_8859_1));

        for (int p = 0; p < pageCount; p++) {
            int contentObjNum = 6 + p * 2;
            String pageDict = "<< /Type /Page /Parent 2 0 R /MediaBox [0 0 595 842] "
                    + "/Resources << /Font << /F1 3 0 R /F2 4 0 R >> >> "
                    + "/Contents " + contentObjNum + " 0 R >>";
            objects.add(pageDict.getBytes(StandardCharsets.ISO_8859_1));

            byte[] streamBytes = pageStreams.get(p).toString().getBytes(StandardCharsets.ISO_8859_1);
            String streamObj = "<< /Length " + streamBytes.length + " >>\nstream\n"
                    + new String(streamBytes, StandardCharsets.ISO_8859_1) + "endstream";
            objects.add(streamObj.getBytes(StandardCharsets.ISO_8859_1));
        }

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        out.write("%PDF-1.4\n".getBytes(StandardCharsets.ISO_8859_1));
        int[] offsets = new int[totalObjects + 1];
        for (int i = 0; i < totalObjects; i++) {
            offsets[i + 1] = out.size();
            out.write(((i + 1) + " 0 obj\n").getBytes(StandardCharsets.ISO_8859_1));
            out.write(objects.get(i));
            out.write("\nendobj\n".getBytes(StandardCharsets.ISO_8859_1));
        }
        int xrefOffset = out.size();
        out.write(("xref\n0 " + (totalObjects + 1) + "\n").getBytes(StandardCharsets.ISO_8859_1));
        out.write("0000000000 65535 f \n".getBytes(StandardCharsets.ISO_8859_1));
        for (int i = 1; i <= totalObjects; i++) {
            out.write(String.format("%010d 00000 n \n", offsets[i]).getBytes(StandardCharsets.ISO_8859_1));
        }
        out.write(("trailer\n<< /Size " + (totalObjects + 1) + " /Root 1 0 R >>\n"
                + "startxref\n" + xrefOffset + "\n%%EOF\n").getBytes(StandardCharsets.ISO_8859_1));

        try (FileOutputStream fos = new FileOutputStream(outputFile)) {
            fos.write(out.toByteArray());
        }
    }

    private static String safePdfText(String text) {
        if (text == null) return "-";
        return text.replaceAll("[\\r\\n]+", " ").replaceAll("[^\\x20-\\xFF]", "?");
    }

    private static String escapePdfString(String text) {
        return text.replace("\\", "\\\\").replace("(", "\\(").replace(")", "\\)");
    }

    private static List<String> wrapText(String text, int maxChars) {
        List<String> result = new ArrayList<>();
        String[] words = text.split("\\s+");
        StringBuilder line = new StringBuilder();
        for (String w : words) {
            if (line.length() > 0 && line.length() + 1 + w.length() > maxChars) {
                result.add(line.toString());
                line.setLength(0);
            }
            if (line.length() > 0) line.append(" ");
            line.append(w);
        }
        if (line.length() > 0) result.add(line.toString());
        if (result.isEmpty()) result.add("");
        return result;
    }
}
