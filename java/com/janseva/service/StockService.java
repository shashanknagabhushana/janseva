package com.janseva.service;

import com.janseva.dto.StockDTO;
import com.janseva.entity.FpsStock;
import com.janseva.exception.BusinessException;
import com.janseva.repository.FpsStockRepository;
import com.janseva.util.Dates;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
public class StockService {

    private final FpsStockRepository repository;
    private final UserService userService;

    public StockService(FpsStockRepository repository, UserService userService) {
        this.repository = repository;
        this.userService = userService;
    }

    @Transactional
    public StockDTO addStock(Integer fpsUserId, BigDecimal rice, BigDecimal wheat,
                             BigDecimal sugar, BigDecimal kerosene) {
        requireNonNegative(rice, "Rice");
        requireNonNegative(wheat, "Wheat");
        requireNonNegative(sugar, "Sugar");
        requireNonNegative(kerosene, "Kerosene");

        FpsStock stock = repository.findForUpdateByFpsUserId(fpsUserId).orElse(null);
        if (stock == null) {
            stock = new FpsStock();
            stock.setFpsUserId(fpsUserId);
            stock.setRiceQty(BigDecimal.ZERO);
            stock.setWheatQty(BigDecimal.ZERO);
            stock.setSugarQty(BigDecimal.ZERO);
            stock.setKeroseneQty(BigDecimal.ZERO);
        }
        stock.setRiceQty(stock.getRiceQty().add(rice));
        stock.setWheatQty(stock.getWheatQty().add(wheat));
        stock.setSugarQty(stock.getSugarQty().add(sugar));
        stock.setKeroseneQty(stock.getKeroseneQty().add(kerosene));
        stock.setLastUpdated(LocalDateTime.now());
        repository.save(stock);
        return toDto(stock);
    }

    @Transactional(readOnly = true)
    public StockDTO getStock(Integer fpsUserId) {
        FpsStock stock = repository.findFirstByFpsUserIdOrderByStockIdAsc(fpsUserId).orElse(null);
        if (stock == null) {
            StockDTO empty = new StockDTO();
            empty.setFpsUserId(fpsUserId);
            empty.setRiceQty(BigDecimal.ZERO);
            empty.setWheatQty(BigDecimal.ZERO);
            empty.setSugarQty(BigDecimal.ZERO);
            empty.setKeroseneQty(BigDecimal.ZERO);
            empty.setFpsName(userService.displayName(fpsUserId));
            return empty;
        }
        return toDto(stock);
    }

    public StockDTO toDto(FpsStock stock) {
        StockDTO dto = new StockDTO();
        dto.setStockId(stock.getStockId());
        dto.setFpsUserId(stock.getFpsUserId());
        dto.setRiceQty(stock.getRiceQty());
        dto.setWheatQty(stock.getWheatQty());
        dto.setSugarQty(stock.getSugarQty());
        dto.setKeroseneQty(stock.getKeroseneQty());
        dto.setLastUpdated(Dates.dateTime(stock.getLastUpdated()));
        dto.setFpsName(userService.displayName(stock.getFpsUserId()));
        return dto;
    }

    private void requireNonNegative(BigDecimal value, String label) {
        if (value == null || value.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException(label + " quantity must be zero or greater.");
        }
    }
}
