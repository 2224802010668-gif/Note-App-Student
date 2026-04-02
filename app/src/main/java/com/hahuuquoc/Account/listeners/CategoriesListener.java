package com.hahuuquoc.Account.listeners;

import com.hahuuquoc.hahuuquoc.models.Category;

public interface CategoriesListener {
    void onCategoryDeleteClicked(Category category, int position);

    void onCategoryEditClicked(Category category, int position);
}
