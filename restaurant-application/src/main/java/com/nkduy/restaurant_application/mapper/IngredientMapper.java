package com.nkduy.restaurant_application.mapper;

import com.nkduy.restaurant_application.ingredient.dto.model.IngredientDto;
import com.nkduy.restaurant_application.ingredient.dto.response.BranchIngredientDto;
import com.nkduy.restaurant_application.ingredient.entity.BranchIngredient;
import com.nkduy.restaurant_application.ingredient.entity.Ingredient;
import org.springframework.stereotype.Component;

@Component
public class IngredientMapper {
    public IngredientDto toIngredientDto(Ingredient ingredient){
        return new IngredientDto(
                ingredient.getId(),
                ingredient.getName(),
                ingredient.getDescription(),
                ingredient.getUnit(),
                ingredient.getStatus()
        );
    }
    public BranchIngredientDto toBranchIngredientDto(BranchIngredient branchIngredient){
        return new BranchIngredientDto(
                toIngredientDto(branchIngredient.getIngredient()),
                branchIngredient.getQuantity(),
                branchIngredient.getStatus()
        );
    }
}
