package com.attraction.service;

import com.attraction.dto.CheckoutRequest;
import com.attraction.dto.CheckoutResponse;
import com.attraction.dto.QrRequest;
import com.attraction.dto.QrResponse;
import com.attraction.entity.BookingItem;
import com.attraction.entity.BookingOrder;
import com.attraction.entity.TicketCategory;
import com.attraction.feign.QrGeneratorClient;
import com.attraction.repository.BookingItemRepository;
import com.attraction.repository.BookingOrderRepository;
import com.attraction.repository.TicketCategoryRepository;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BookingService {

    private final TicketCategoryRepository ticketCategoryRepository;
    private final BookingOrderRepository bookingOrderRepository;
    private final BookingItemRepository bookingItemRepository;
    private final QrGeneratorClient qrGeneratorClient;

    @Transactional
    public CheckoutResponse checkout(CheckoutRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();

        List<Long> ticketCategoryIds = request.getItems().stream()
                .map(CheckoutRequest.TicketItem::getTicketCategoryId)
                .collect(Collectors.toList());

        List<TicketCategory> ticketCategories = ticketCategoryRepository.findAllById(ticketCategoryIds);
        Map<Long, TicketCategory> categoryMap = ticketCategories.stream()
                .collect(Collectors.toMap(TicketCategory::getId, category -> category));

        BigDecimal totalAmount = request.getItems().stream()
                .mapToDouble(item -> {
                    TicketCategory category = categoryMap.get(item.getTicketCategoryId());
                    return category.getPrice().doubleValue() * item.getQuantity();
                })
                .mapToObj(BigDecimal::valueOf)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        request.getItems().stream()
                .forEach(item -> {
                    TicketCategory category = categoryMap.get(item.getTicketCategoryId());
                    category.setRemainingQuantity(category.getRemainingQuantity() - item.getQuantity());
                    ticketCategoryRepository.save(category);
                });

        BookingOrder bookingOrder = new BookingOrder();
        bookingOrder.setFanId(extractUserIdFromAuthentication());
        bookingOrder.setTotalAmount(totalAmount);
        bookingOrder.setStatus(BookingOrder.BookingStatus.PENDING_QR);
        bookingOrder = bookingOrderRepository.save(bookingOrder);

        String qrCodeUrl = null;
        BookingOrder.BookingStatus finalStatus = BookingOrder.BookingStatus.PENDING_QR;

        try {
            QrRequest qrRequest = new QrRequest(bookingOrder.getId(), email);
            QrResponse qrResponse = qrGeneratorClient.generateQrCode(qrRequest);
            qrCodeUrl = qrResponse.getQrCodeUrl();
            finalStatus = BookingOrder.BookingStatus.SUCCESS;
        } catch (FeignException | Exception e) {
            qrCodeUrl = null;
            finalStatus = BookingOrder.BookingStatus.PENDING_QR;
        }

        bookingOrder.setQrCodeUrl(qrCodeUrl);
        bookingOrder.setStatus(finalStatus);
        bookingOrder = bookingOrderRepository.save(bookingOrder);

        request.getItems().stream()
                .forEach(item -> {
                    TicketCategory category = categoryMap.get(item.getTicketCategoryId());
                    BookingItem bookingItem = new BookingItem();
                    bookingItem.setOrderId(bookingOrder.getId());
                    bookingItem.setTicketCategoryId(item.getTicketCategoryId());
                    bookingItem.setQuantity(item.getQuantity());
                    bookingItem.setSubTotal(category.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
                    bookingItemRepository.save(bookingItem);
                });

        return new CheckoutResponse(bookingOrder.getId(), totalAmount, qrCodeUrl, finalStatus.name());
    }

    private Long extractUserIdFromAuthentication() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return 1L;
    }
}
