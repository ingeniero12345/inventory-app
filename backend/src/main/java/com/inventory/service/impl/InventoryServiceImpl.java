package com.inventory.service.impl;

import com.inventory.dto.request.InventoryRequest;
import com.inventory.dto.response.*;
import com.inventory.entity.*;
import com.inventory.exception.*;
import com.inventory.repository.*;
import com.inventory.service.InventoryService;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import com.itextpdf.text.pdf.draw.LineSeparator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service @RequiredArgsConstructor @Transactional(readOnly = true) @Slf4j
public class InventoryServiceImpl implements InventoryService {

    private final InventoryRepository inventoryRepo;
    private final ProductRepository productRepo;
    private final CompanyRepository companyRepo;

    @Override @Transactional
    public InventoryResponse save(InventoryRequest r) {
        inventoryRepo.findByProductIdAndCompanyNit(r.getProductId(), r.getCompanyNit())
            .ifPresent(i -> { throw new BusinessException("Inventory entry already exists. Use update."); });
        Product product = productRepo.findById(r.getProductId())
            .orElseThrow(() -> new ResourceNotFoundException("Product","id",r.getProductId()));
        Company company = companyRepo.findById(r.getCompanyNit())
            .orElseThrow(() -> new ResourceNotFoundException("Company","nit",r.getCompanyNit()));
        Inventory inv = Inventory.builder()
            .product(product).company(company)
            .quantity(r.getQuantity())
            .minStock(r.getMinStock() != null ? r.getMinStock() : 0).build();
        return toDto(inventoryRepo.save(inv));
    }

    @Override @Transactional
    public InventoryResponse update(Long id, InventoryRequest r) {
        Inventory inv = get(id);
        inv.setQuantity(r.getQuantity());
        if (r.getMinStock() != null) inv.setMinStock(r.getMinStock());
        return toDto(inventoryRepo.save(inv));
    }

    @Override @Transactional
    public void delete(Long id) { inventoryRepo.delete(get(id)); }

    @Override public InventoryResponse findById(Long id) { return toDto(get(id)); }

    @Override
    public PageResponse<InventoryResponse> findByCompany(String nit, Pageable p) {
        return PageResponse.from(inventoryRepo.findByCompanyNit(nit, p).map(this::toDto));
    }

    @Override
    public byte[] generatePdf(String nit) {
        Company company = companyRepo.findById(nit)
            .orElseThrow(() -> new ResourceNotFoundException("Company","nit",nit));
        List<Inventory> items = inventoryRepo.findByCompanyNitWithDetails(nit);
        try { return buildPdf(company, items); }
        catch (DocumentException e) { throw new RuntimeException("PDF generation failed", e); }
    }

    // ── PDF builder ────────────────────────────────────────────────────────────
    private byte[] buildPdf(Company company, List<Inventory> items) throws DocumentException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document doc = new Document(PageSize.A4, 40, 40, 60, 40);
        PdfWriter.getInstance(doc, out);
        doc.open();

        // Colours
        BaseColor primary   = new BaseColor(30,  64, 175);   // blue-800
        BaseColor rowAlt    = new BaseColor(239, 246, 255);  // blue-50
        BaseColor borderClr = new BaseColor(209, 213, 219);  // gray-300

        // Fonts
        Font fTitle   = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 20, primary);
        Font fSub     = FontFactory.getFont(FontFactory.HELVETICA, 10, BaseColor.DARK_GRAY);
        Font fSubBold = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, BaseColor.DARK_GRAY);
        Font fHdr     = FontFactory.getFont(FontFactory.HELVETICA_BOLD,  9, BaseColor.WHITE);
        Font fCell    = FontFactory.getFont(FontFactory.HELVETICA,        9, BaseColor.DARK_GRAY);
        Font fLow     = FontFactory.getFont(FontFactory.HELVETICA_BOLD,  9, new BaseColor(220,38,38));

        // Title block
        Paragraph title = new Paragraph("INVENTORY REPORT", fTitle);
        title.setAlignment(Element.ALIGN_CENTER);
        title.setSpacingAfter(4);
        doc.add(title);

        // Separator line
        LineSeparator line = new LineSeparator(2f, 100f, primary, Element.ALIGN_CENTER, -5);
        doc.add(new Chunk(line));

        // Company info
        Paragraph info = new Paragraph();
        info.setSpacingBefore(10); info.setSpacingAfter(16);
        info.add(new Chunk("Company: ", fSubBold)); info.add(new Chunk(company.getName() + "\n", fSub));
        info.add(new Chunk("NIT: ",     fSubBold)); info.add(new Chunk(company.getNit()  + "\n", fSub));
        info.add(new Chunk("Address: ", fSubBold)); info.add(new Chunk(nvl(company.getAddress()) + "\n", fSub));
        info.add(new Chunk("Phone: ",   fSubBold)); info.add(new Chunk(nvl(company.getPhone())   + "\n", fSub));
        info.add(new Chunk("Generated: ",fSubBold));
        info.add(new Chunk(LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")), fSub));
        doc.add(info);

        // Table
        PdfPTable table = new PdfPTable(7);
        table.setWidthPercentage(100);
        table.setWidths(new float[]{1.4f, 2.8f, 1.1f, 1.1f, 1.6f, 1.6f, 1.2f});

        for (String h : new String[]{"Code","Product","Qty","Min Stock","Price COP","Price USD","Status"}) {
            PdfPCell c = new PdfPCell(new Phrase(h, fHdr));
            c.setBackgroundColor(primary); c.setPadding(7);
            c.setHorizontalAlignment(Element.ALIGN_CENTER);
            c.setBorderColor(BaseColor.WHITE);
            table.addCell(c);
        }

        boolean alt = false;
        for (Inventory inv : items) {
            BaseColor bg = alt ? rowAlt : BaseColor.WHITE;
            Product p = inv.getProduct();
            boolean low = inv.getQuantity() <= inv.getMinStock();

            addCell(table, p.getCode(),        fCell, bg, borderClr, Element.ALIGN_LEFT);
            addCell(table, p.getName(),        fCell, bg, borderClr, Element.ALIGN_LEFT);
            addCell(table, String.valueOf(inv.getQuantity()), low ? fLow : fCell, bg, borderClr, Element.ALIGN_CENTER);
            addCell(table, String.valueOf(inv.getMinStock()), fCell, bg, borderClr, Element.ALIGN_CENTER);
            addCell(table, fmt(p.getPriceCop()),   fCell, bg, borderClr, Element.ALIGN_RIGHT);
            addCell(table, fmt(p.getPriceUsd()),   fCell, bg, borderClr, Element.ALIGN_RIGHT);
            addCell(table, low ? "⚠ LOW" : "OK",   low ? fLow : fCell, bg, borderClr, Element.ALIGN_CENTER);
            alt = !alt;
        }
        doc.add(table);

        // Summary
        Paragraph summary = new Paragraph();
        summary.setSpacingBefore(14);
        summary.add(new Chunk("Total items: ", fSubBold));
        summary.add(new Chunk(String.valueOf(items.size()), fSub));
        long lowCount = items.stream().filter(i -> i.getQuantity() <= i.getMinStock()).count();
        if (lowCount > 0) {
            summary.add(new Chunk("   |   Low stock alerts: ", fSubBold));
            summary.add(new Chunk(String.valueOf(lowCount), fLow));
        }
        doc.add(summary);

        doc.close();
        return out.toByteArray();
    }

    private void addCell(PdfPTable t, String txt, Font f, BaseColor bg, BaseColor border, int align) {
        PdfPCell c = new PdfPCell(new Phrase(txt != null ? txt : "-", f));
        c.setBackgroundColor(bg); c.setPadding(6);
        c.setHorizontalAlignment(align); c.setBorderColor(border);
        t.addCell(c);
    }

    private String fmt(BigDecimal v) {
        return v == null ? "-" : String.format("%,.2f", v);
    }

    private String nvl(String s) { return s != null ? s : "-"; }

    private Inventory get(Long id) {
        return inventoryRepo.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Inventory","id",id));
    }

    private InventoryResponse toDto(Inventory i) {
        Product p = i.getProduct(); Company c = i.getCompany();
        return InventoryResponse.builder()
            .id(i.getId()).productId(p.getId())
            .productCode(p.getCode()).productName(p.getName())
            .productPriceCop(p.getPriceCop()).productPriceUsd(p.getPriceUsd())
            .companyNit(c.getNit()).companyName(c.getName())
            .quantity(i.getQuantity()).minStock(i.getMinStock())
            .lowStock(i.getQuantity() <= i.getMinStock())
            .updatedAt(i.getUpdatedAt()).build();
    }
}
