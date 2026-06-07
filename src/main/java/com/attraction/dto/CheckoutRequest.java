package com.attraction.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CheckoutRequest {
    private List<TicketItem> items;
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TicketItem {
        private Long ticketCategoryId;
        private Integer quantity;
    }
}
