package de.kitshn.ui.view.recipe.details

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.DateRange
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Reorder
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import kitshn.shared.generated.resources.Res
import kitshn.shared.generated.resources.action_add_to_favorites
import kitshn.shared.generated.resources.action_add_to_meal_plan
import kitshn.shared.generated.resources.action_add_to_shopping
import kitshn.shared.generated.resources.action_delete
import kitshn.shared.generated.resources.action_edit
import kitshn.shared.generated.resources.action_hide_step_ingredients
import kitshn.shared.generated.resources.action_manage_recipe_books
import kitshn.shared.generated.resources.action_remove_from_favorites
import kitshn.shared.generated.resources.action_share
import kitshn.shared.generated.resources.action_show_step_ingredients
import kitshn.shared.generated.resources.common_allocate_ingredients
import org.jetbrains.compose.resources.stringResource

@Composable
fun RecipeDetailsDropdown(
    expanded: Boolean,
    isFavorite: Boolean,
    hideStepIngredients: Boolean?,
    onToggleFavorite: () -> Unit,
    onEdit: () -> Unit,
    onShare: () -> Unit,
    onDelete: () -> Unit,
    onManageRecipeBooks: () -> Unit,
    onAddToMealPlan: () -> Unit,
    onAddToShopping: () -> Unit,
    onAllocateIngredients: () -> Unit,
    onToggleStepIngredients: () -> Unit,
    onDismiss: () -> Unit
) {
    DropdownMenu(
        expanded = expanded,
        shape = RoundedCornerShape(16.dp),
        onDismissRequest = {
            onDismiss()
        }
    ) {
        RecipeDetailsDropdownContent(
            isFavorite = isFavorite,
            hideStepIngredients = hideStepIngredients,
            onToggleFavorite = onToggleFavorite,
            onEdit = onEdit,
            onShare = onShare,
            onDelete = onDelete,
            onManageRecipeBooks = onManageRecipeBooks,
            onAddToMealPlan = onAddToMealPlan,
            onAddToShopping = onAddToShopping,
            onAllocateIngredients = onAllocateIngredients,
            onToggleStepIngredients = onToggleStepIngredients,
            onDismiss = onDismiss
        )
    }
}

@Composable
fun RecipeDetailsDropdownContent(
    isFavorite: Boolean,
    hideStepIngredients: Boolean?,
    onToggleFavorite: () -> Unit,
    onEdit: () -> Unit,
    onShare: () -> Unit,
    onDelete: () -> Unit,
    onManageRecipeBooks: () -> Unit,
    onAddToMealPlan: () -> Unit,
    onAddToShopping: () -> Unit,
    onAllocateIngredients: () -> Unit,
    onToggleStepIngredients: () -> Unit,
    onDismiss: () -> Unit
) {
    val favoriteLabel = stringResource(
        if(isFavorite) Res.string.action_remove_from_favorites else Res.string.action_add_to_favorites
    )

    DropdownMenuItem(
        leadingIcon = {
            Icon(
                if(isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                favoriteLabel
            )
        },
        text = {
            Text(favoriteLabel)
        },
        onClick = {
            onDismiss()
            onToggleFavorite()
        }
    )

    DropdownMenuItem(
        leadingIcon = {
            Icon(Icons.Rounded.Edit, stringResource(Res.string.action_edit))
        },
        text = {
            Text(stringResource(Res.string.action_edit))
        },
        onClick = {
            onDismiss()
            onEdit()
        }
    )

    DropdownMenuItem(
        leadingIcon = {
            Icon(Icons.Rounded.Share, stringResource(Res.string.action_share))
        },
        text = {
            Text(stringResource(Res.string.action_share))
        },
        onClick = {
            onDismiss()
            onShare()
        }
    )

    HorizontalDivider()

    DropdownMenuItem(
        leadingIcon = {
            Icon(Icons.Rounded.Book, stringResource(Res.string.action_manage_recipe_books))
        },
        text = {
            Text(stringResource(Res.string.action_manage_recipe_books))
        },
        onClick = {
            onDismiss()
            onManageRecipeBooks()
        }
    )

    DropdownMenuItem(
        leadingIcon = {
            Icon(Icons.Rounded.DateRange, stringResource(Res.string.action_add_to_meal_plan))
        },
        text = {
            Text(stringResource(Res.string.action_add_to_meal_plan))
        },
        onClick = {
            onDismiss()
            onAddToMealPlan()
        }
    )

    DropdownMenuItem(
        leadingIcon = {
            Icon(Icons.Rounded.ShoppingCart, stringResource(Res.string.action_add_to_shopping))
        },
        text = {
            Text(stringResource(Res.string.action_add_to_shopping))
        },
        onClick = {
            onDismiss()
            onAddToShopping()
        }
    )

    DropdownMenuItem(
        leadingIcon = {
            Icon(Icons.Rounded.Reorder, stringResource(Res.string.common_allocate_ingredients))
        },
        text = {
            Text(stringResource(Res.string.common_allocate_ingredients))
        },
        onClick = {
            onDismiss()
            onAllocateIngredients()
        }
    )

    // null: the recipe has no list outside of its steps
    if(hideStepIngredients != null) {
        val stepIngredientsLabel = stringResource(
            if(hideStepIngredients) Res.string.action_show_step_ingredients else Res.string.action_hide_step_ingredients
        )

        DropdownMenuItem(
            leadingIcon = {
                Icon(
                    if(hideStepIngredients) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                    stepIngredientsLabel
                )
            },
            text = {
                Text(stepIngredientsLabel)
            },
            onClick = {
                onDismiss()
                onToggleStepIngredients()
            }
        )
    }

    HorizontalDivider()

    DropdownMenuItem(
        leadingIcon = {
            Icon(Icons.Rounded.Delete, stringResource(Res.string.action_delete))
        },
        text = {
            Text(stringResource(Res.string.action_delete))
        },
        colors = MenuDefaults.itemColors(
            textColor = MaterialTheme.colorScheme.error,
            leadingIconColor = MaterialTheme.colorScheme.error
        ),
        onClick = {
            onDismiss()
            onDelete()
        }
    )
}
