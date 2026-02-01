package com.example.recipee.dto.response;

import java.time.LocalDateTime;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ShoppingListDTO {
    private Long id;
    private String name;
    private LocalDateTime weekStartDate;
    private List<ShoppingListItemDTO> items;
}
