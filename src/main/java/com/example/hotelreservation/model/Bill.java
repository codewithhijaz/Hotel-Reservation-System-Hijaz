package com.example.hotelreservation.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

@Entity
@Table(name = "bills")
public class Bill {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long billId;

    @NotNull(message = "Reservation is required for a bill.")
    @OneToOne(optional = false, fetch = FetchType.EAGER)
    @JoinColumn(name = "reservation_id", unique = true, nullable = false)
    private Reservation reservation;

    @NotNull(message = "Room subtotal is required.")
    @DecimalMin(value = "0.00", message = "Room subtotal cannot be negative.")
    @Digits(integer = 10, fraction = 2, message = "Subtotal format must have at most 10 integer digits and 2 decimal places.")
    @Column(precision = 12, scale = 2, nullable = false)
    private BigDecimal subtotal = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

    @NotNull(message = "Tax amount is required.")
    @DecimalMin(value = "0.00", message = "Tax amount cannot be negative.")
    @Digits(integer = 10, fraction = 2, message = "Tax format must have at most 10 integer digits and 2 decimal places.")
    @Column(name = "tax_amount", precision = 12, scale = 2, nullable = false)
    private BigDecimal taxAmount = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

    @NotNull(message = "Discount amount is required.")
    @DecimalMin(value = "0.00", message = "Discount cannot be negative.")
    @Digits(integer = 10, fraction = 2, message = "Discount format must have at most 10 integer digits and 2 decimal places.")
    @Column(name = "discount_amount", precision = 12, scale = 2, nullable = false)
    private BigDecimal discountAmount = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

    @NotNull(message = "Additional charges is required.")
    @DecimalMin(value = "0.00", message = "Additional charges cannot be negative.")
    @Digits(integer = 10, fraction = 2, message = "Additional charges format must have at most 10 integer digits and 2 decimal places.")
    @Column(name = "additional_charges", precision = 12, scale = 2, nullable = false)
    private BigDecimal additionalCharges = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

    @NotNull(message = "Final invoice total amount is required.")
    @DecimalMin(value = "0.00", message = "Final invoice total amount cannot be negative.")
    @Digits(integer = 10, fraction = 2, message = "Amount format must have at most 10 integer digits and 2 decimal places.")
    @Column(precision = 12, scale = 2, nullable = false)
    private BigDecimal amount = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

    @NotNull(message = "Paid amount is required.")
    @DecimalMin(value = "0.00", message = "Paid amount cannot be negative.")
    @Digits(integer = 10, fraction = 2, message = "Paid amount format must have at most 10 integer digits and 2 decimal places.")
    @Column(name = "paid_amount", precision = 12, scale = 2, nullable = false)
    private BigDecimal paidAmount = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

    @NotNull(message = "Refund amount is required.")
    @DecimalMin(value = "0.00", message = "Refund amount cannot be negative.")
    @Digits(integer = 10, fraction = 2, message = "Refund amount format must have at most 10 integer digits and 2 decimal places.")
    @Column(name = "refund_amount", precision = 12, scale = 2, nullable = false)
    private BigDecimal refundAmount = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

    @NotNull(message = "Payment status is required.")
    @Enumerated(EnumType.STRING)
    @Column(name = "payment_status", nullable = false, length = 20)
    private PaymentStatus paymentStatus = PaymentStatus.PENDING;

    @Column(name = "payment_method", length = 50)
    private String paymentMethod;

    @Column(name = "invoice_number", length = 60)
    private String invoiceNumber;

    @NotNull
    @Column(name = "generated_at", nullable = false)
    private LocalDateTime generatedAt = LocalDateTime.now();

    @Column(name = "paid_at")
    private LocalDateTime paidAt;

    @Column(name = "refunded_at")
    private LocalDateTime refundedAt;

    public Bill() {
    }

    public Bill(Reservation reservation, BigDecimal amount) {
        this.reservation = reservation;
        BigDecimal valid = amount != null ? amount.setScale(2, RoundingMode.HALF_UP) : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        this.subtotal = valid;
        this.taxAmount = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        this.discountAmount = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        this.additionalCharges = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        this.amount = valid;
        this.paidAmount = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        this.refundAmount = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        this.paymentStatus = PaymentStatus.PENDING;
        this.generatedAt = LocalDateTime.now();
        generateInvoiceNumber();
    }

    public Bill(Reservation reservation, Double amount) {
        this(reservation, amount != null ? BigDecimal.valueOf(amount) : null);
    }

    public Bill(Reservation reservation, BigDecimal subtotal, BigDecimal taxAmount, BigDecimal discountAmount, BigDecimal additionalCharges) {
        this.reservation = reservation;
        this.subtotal = subtotal != null ? subtotal.setScale(2, RoundingMode.HALF_UP) : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        this.taxAmount = taxAmount != null ? taxAmount.setScale(2, RoundingMode.HALF_UP) : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        this.discountAmount = discountAmount != null ? discountAmount.setScale(2, RoundingMode.HALF_UP) : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        this.additionalCharges = additionalCharges != null ? additionalCharges.setScale(2, RoundingMode.HALF_UP) : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        recalculateTotal();
        this.paidAmount = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        this.refundAmount = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        this.paymentStatus = PaymentStatus.PENDING;
        this.generatedAt = LocalDateTime.now();
        generateInvoiceNumber();
    }

    @PrePersist
    public void generateInvoiceNumber() {
        if (this.invoiceNumber == null || this.invoiceNumber.isBlank()) {
            Long resId = reservation != null ? reservation.getReservationId() : null;
            this.invoiceNumber = "INV-" + (resId != null ? resId : System.currentTimeMillis());
        }
    }

    public void recalculateTotal() {
        BigDecimal base = this.subtotal != null ? this.subtotal : BigDecimal.ZERO;
        BigDecimal tax = this.taxAmount != null ? this.taxAmount : BigDecimal.ZERO;
        BigDecimal extras = this.additionalCharges != null ? this.additionalCharges : BigDecimal.ZERO;
        BigDecimal discount = this.discountAmount != null ? this.discountAmount : BigDecimal.ZERO;

        BigDecimal total = base.add(tax).add(extras).subtract(discount);
        if (total.compareTo(BigDecimal.ZERO) < 0) {
            total = BigDecimal.ZERO;
        }
        this.amount = total.setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal getBalanceDue() {
        BigDecimal total = this.amount != null ? this.amount : BigDecimal.ZERO;
        BigDecimal paid = this.paidAmount != null ? this.paidAmount : BigDecimal.ZERO;
        BigDecimal balance = total.subtract(paid);
        return balance.compareTo(BigDecimal.ZERO) < 0 ? BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP) : balance.setScale(2, RoundingMode.HALF_UP);
    }

    public Long getBillId() {
        return billId;
    }

    public void setBillId(Long billId) {
        this.billId = billId;
    }

    public Reservation getReservation() {
        return reservation;
    }

    public void setReservation(Reservation reservation) {
        this.reservation = reservation;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal != null ? subtotal.setScale(2, RoundingMode.HALF_UP) : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        recalculateTotal();
    }

    public BigDecimal getTaxAmount() {
        return taxAmount;
    }

    public void setTaxAmount(BigDecimal taxAmount) {
        this.taxAmount = taxAmount != null ? taxAmount.setScale(2, RoundingMode.HALF_UP) : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        recalculateTotal();
    }

    public BigDecimal getDiscountAmount() {
        return discountAmount;
    }

    public void setDiscountAmount(BigDecimal discountAmount) {
        this.discountAmount = discountAmount != null ? discountAmount.setScale(2, RoundingMode.HALF_UP) : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        recalculateTotal();
    }

    public BigDecimal getAdditionalCharges() {
        return additionalCharges;
    }

    public void setAdditionalCharges(BigDecimal additionalCharges) {
        this.additionalCharges = additionalCharges != null ? additionalCharges.setScale(2, RoundingMode.HALF_UP) : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        recalculateTotal();
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount != null ? amount.setScale(2, RoundingMode.HALF_UP) : null;
    }

    public BigDecimal getTotalAmount() {
        return amount;
    }

    public BigDecimal getPaidAmount() {
        return paidAmount;
    }

    public void setPaidAmount(BigDecimal paidAmount) {
        this.paidAmount = paidAmount != null ? paidAmount.setScale(2, RoundingMode.HALF_UP) : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal getRefundAmount() {
        return refundAmount;
    }

    public void setRefundAmount(BigDecimal refundAmount) {
        this.refundAmount = refundAmount != null ? refundAmount.setScale(2, RoundingMode.HALF_UP) : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
    }

    public PaymentStatus getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(PaymentStatus paymentStatus) {
        this.paymentStatus = paymentStatus != null ? paymentStatus : PaymentStatus.PENDING;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getInvoiceNumber() {
        return invoiceNumber;
    }

    public void setInvoiceNumber(String invoiceNumber) {
        this.invoiceNumber = invoiceNumber;
    }

    public LocalDateTime getGeneratedAt() {
        return generatedAt;
    }

    public void setGeneratedAt(LocalDateTime generatedAt) {
        this.generatedAt = generatedAt != null ? generatedAt : LocalDateTime.now();
    }

    public LocalDateTime getPaidAt() {
        return paidAt;
    }

    public void setPaidAt(LocalDateTime paidAt) {
        this.paidAt = paidAt;
    }

    public LocalDateTime getRefundedAt() {
        return refundedAt;
    }

    public void setRefundedAt(LocalDateTime refundedAt) {
        this.refundedAt = refundedAt;
    }
}
