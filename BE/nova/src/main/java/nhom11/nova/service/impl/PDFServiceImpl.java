package nhom11.nova.service.impl;

import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import lombok.RequiredArgsConstructor;
import nhom11.nova.entity.*;
import nhom11.nova.service.PDFService;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;

/**
 * nova
 * Author: Phi Hoàng
 * Date: 23/09/2026
 */
@Service
@RequiredArgsConstructor
public class PDFServiceImpl implements PDFService {

    @Override
    public byte[] generateReceiptPDF(Receipt receipt) {
        try {
            ByteArrayOutputStream outputStream =
                    new ByteArrayOutputStream();

            Document document = new Document(
                    PageSize.A4,
                    36,
                    36,
                    40,
                    40
            );

            PdfWriter.getInstance(document, outputStream);

            document.open();

            Payment payment = receipt.getPayment();
            Order order = payment.getOrder();
            User user = order.getUser();

            /*
             * ==========================
             * 1. HEADER
             * ==========================
             */

            Paragraph storeName = new Paragraph(
                    "NOVATECH",
                    new Font(
                            Font.HELVETICA,
                            22,
                            Font.BOLD
                    )
            );

            storeName.setAlignment(Element.ALIGN_CENTER);
            document.add(storeName);

            Paragraph storeDescription = new Paragraph(
                    "Computer & Technology Store",
                    new Font(
                            Font.HELVETICA,
                            10,
                            Font.NORMAL
                    )
            );

            storeDescription.setAlignment(
                    Element.ALIGN_CENTER
            );

            document.add(storeDescription);

            document.add(
                    new Paragraph(" ")
            );

            Paragraph title = new Paragraph(
                    "HÓA ĐƠN THANH TOÁN",
                    new Font(
                            Font.HELVETICA,
                            16,
                            Font.BOLD
                    )
            );

            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);

            document.add(
                    new Paragraph(" ")
            );

            /*
             * ==========================
             * 2. RECEIPT INFORMATION
             * ==========================
             */

            PdfPTable receiptInfo = new PdfPTable(2);

            receiptInfo.setWidthPercentage(100);

            receiptInfo.setWidths(
                    new float[]{1, 2}
            );

            addInfoRow(
                    receiptInfo,
                    "Mã hóa đơn",
                    receipt.getReceiptId().toString()
            );

            addInfoRow(
                    receiptInfo,
                    "Mã đơn hàng",
                    order.getOrderId()
            );

            addInfoRow(
                    receiptInfo,
                    "Ngày thanh toán",
                    payment.getPaymentDate() != null
                            ? payment.getPaymentDate()
                              .format(
                                      DateTimeFormatter.ofPattern(
                                              "dd/MM/yyyy HH:mm"
                                      )
                              )
                            : "Chưa thanh toán"
            );

            document.add(receiptInfo);

            document.add(
                    new Paragraph(" ")
            );

            /*
             * ==========================
             * 3. CUSTOMER INFORMATION
             * ==========================
             */

            Paragraph customerTitle = new Paragraph(
                    "THÔNG TIN KHÁCH HÀNG",
                    new Font(
                            Font.HELVETICA,
                            12,
                            Font.BOLD
                    )
            );

            document.add(customerTitle);

            PdfPTable customerTable =
                    new PdfPTable(2);

            customerTable.setWidthPercentage(100);

            customerTable.setWidths(
                    new float[]{1, 2}
            );

            addInfoRow(
                    customerTable,
                    "Họ và tên",
                    user.getFullName()
            );

            addInfoRow(
                    customerTable,
                    "Email",
                    user.getEmail()
            );

            addInfoRow(
                    customerTable,
                    "Số điện thoại",
                    user.getPhone()
            );

            addInfoRow(
                    customerTable,
                    "Địa chỉ",
                    user.getAddress()
            );

            document.add(customerTable);

            document.add(
                    new Paragraph(" ")
            );

            /*
             * ==========================
             * 4. PRODUCT TABLE
             * ==========================
             */

            Paragraph productTitle = new Paragraph(
                    "CHI TIẾT ĐƠN HÀNG",
                    new Font(
                            Font.HELVETICA,
                            12,
                            Font.BOLD
                    )
            );

            document.add(productTitle);

            PdfPTable productTable =
                    new PdfPTable(5);

            productTable.setWidthPercentage(100);

            productTable.setWidths(
                    new float[]{
                            0.5f,
                            3f,
                            1f,
                            1.5f,
                            1.7f
                    }
            );

            addHeaderCell(productTable, "STT");
            addHeaderCell(productTable, "Sản phẩm");
            addHeaderCell(productTable, "SL");
            addHeaderCell(productTable, "Đơn giá");
            addHeaderCell(productTable, "Thành tiền");

            int index = 1;

            for (OrderDetail detail : order.getOrderDetails()) {

                addCell(
                        productTable,
                        String.valueOf(index++)
                );

                addCell(
                        productTable,
                        detail.getProduct().getName()
                );

                addCell(
                        productTable,
                        String.valueOf(
                                detail.getQuantity()
                        )
                );

                addCell(
                        productTable,
                        formatMoney(
                                detail.getUnitPrice()
                        )
                );

                addCell(
                        productTable,
                        formatMoney(
                                detail.getSubtotal()
                        )
                );
            }

            document.add(productTable);

            document.add(
                    new Paragraph(" ")
            );

            /*
             * ==========================
             * 5. PAYMENT INFORMATION
             * ==========================
             */

            Paragraph paymentTitle = new Paragraph(
                    "THÔNG TIN THANH TOÁN",
                    new Font(
                            Font.HELVETICA,
                            12,
                            Font.BOLD
                    )
            );

            document.add(paymentTitle);

            PdfPTable paymentTable =
                    new PdfPTable(2);

            paymentTable.setWidthPercentage(100);

            addInfoRow(
                    paymentTable,
                    "Phương thức thanh toán",
                    payment.getPaymentMethod().toString()
            );

            addInfoRow(
                    paymentTable,
                    "Trạng thái",
                    payment.getStatus().toString()
            );

            addInfoRow(
                    paymentTable,
                    "Tổng thanh toán",
                    formatMoney(receipt.getAmount())
            );

            document.add(paymentTable);

            /*
             * ==========================
             * 6. NOTE
             * ==========================
             */

            if (receipt.getNote() != null
                    && !receipt.getNote().isBlank()) {

                document.add(
                        new Paragraph(" ")
                );

                Paragraph note = new Paragraph(
                        "Ghi chú: " + receipt.getNote(),
                        new Font(
                                Font.HELVETICA,
                                10
                        )
                );

                document.add(note);
            }

            /*
             * ==========================
             * 7. FOOTER
             * ==========================
             */

            document.add(
                    new Paragraph(" ")
            );

            Paragraph thankYou = new Paragraph(
                    "Cảm ơn quý khách đã mua hàng tại NOVATECH!",
                    new Font(
                            Font.HELVETICA,
                            11,
                            Font.BOLD
                    )
            );

            thankYou.setAlignment(
                    Element.ALIGN_CENTER
            );

            document.add(thankYou);

            Paragraph footer = new Paragraph(
                    "Hóa đơn được tạo tự động bởi hệ thống NOVATECH.",
                    new Font(
                            Font.HELVETICA,
                            8
                    )
            );

            footer.setAlignment(
                    Element.ALIGN_CENTER
            );

            document.add(footer);

            document.close();

            return outputStream.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Không thể tạo file PDF ",e);
        }
    }

    private void addInfoRow(
            PdfPTable table,
            String label,
            String value
    ) {
        PdfPCell labelCell =
                new PdfPCell(
                        new Phrase(
                                label,
                                new Font(
                                        Font.HELVETICA,
                                        10,
                                        Font.BOLD
                                )
                        )
                );

        PdfPCell valueCell =
                new PdfPCell(
                        new Phrase(
                                value != null ? value : "",
                                new Font(
                                        Font.HELVETICA,
                                        10
                                )
                        )
                );

        labelCell.setPadding(6);
        valueCell.setPadding(6);

        table.addCell(labelCell);
        table.addCell(valueCell);
    }

    private void addHeaderCell(
            PdfPTable table,
            String text
    ) {
        PdfPCell cell =
                new PdfPCell(
                        new Phrase(
                                text,
                                new Font(
                                        Font.HELVETICA,
                                        10,
                                        Font.BOLD
                                )
                        )
                );

        cell.setHorizontalAlignment(
                Element.ALIGN_CENTER
        );

        cell.setPadding(6);

        table.addCell(cell);
    }

    private void addCell(
            PdfPTable table,
            String text
    ) {
        PdfPCell cell =
                new PdfPCell(
                        new Phrase(
                                text != null ? text : "",
                                new Font(
                                        Font.HELVETICA,
                                        9
                                )
                        )
                );

        cell.setPadding(5);

        table.addCell(cell);
    }

    private String formatMoney(BigDecimal amount) {
        if (amount == null) {
            return "0 VNĐ";
        }

        return String.format(
                "%,.0f VNĐ",
                amount
        );
    }
}
