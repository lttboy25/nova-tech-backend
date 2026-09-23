package nhom11.nova.service;

import nhom11.nova.entity.Receipt;

/**
 * nova
 * Author: Phi Hoàng
 * Date: 23/09/2026
 */
public interface PDFService {
    byte[] generateReceiptPDF(Receipt receipt);
}
