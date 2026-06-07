package com.attraction.service;

import com.attraction.dto.TicketCategoryDTO;
import com.attraction.entity.Concert;
import com.attraction.entity.TicketCategory;
import com.attraction.repository.ConcertRepository;
import com.attraction.repository.TicketCategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TicketService {

    private final TicketCategoryRepository ticketCategoryRepository;
    private final ConcertRepository concertRepository;

    public Map<Long, List<TicketCategoryDTO>> getAvailableTicketsGroupedByConcert() {
        List<TicketCategory> allCategories = ticketCategoryRepository.findAll();
        
        List<Concert> allConcerts = concertRepository.findAll();
        Map<Long, String> concertNames = allConcerts.stream()
                .collect(Collectors.toMap(Concert::getId, Concert::getName));

        return allCategories.stream()
                .filter(category -> category.getRemainingQuantity() > 0)
                .map(category -> {
                    TicketCategoryDTO dto = new TicketCategoryDTO();
                    dto.setId(category.getId());
                    dto.setConcertId(category.getConcertId());
                    dto.setConcertName(concertNames.get(category.getConcertId()));
                    dto.setName(category.getName());
                    dto.setPrice(category.getPrice());
                    dto.setRemainingQuantity(category.getRemainingQuantity());
                    return dto;
                })
                .collect(Collectors.groupingBy(TicketCategoryDTO::getConcertId));
    }
}
