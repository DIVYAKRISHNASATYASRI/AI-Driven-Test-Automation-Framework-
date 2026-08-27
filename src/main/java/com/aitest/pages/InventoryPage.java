package com.aitest.pages;

import org.openqa.selenium.By;

/**
 * SauceDemo inventory (products) page after successful login.
 */
public class InventoryPage extends BasePage {

    private final By title = By.cssSelector(".title");
    private final By inventoryContainer = By.id("inventory_container");
    private final By cartBadge = By.cssSelector(".shopping_cart_badge");
    private final By addBackpack = By.id("add-to-cart-sauce-labs-backpack");

    public boolean isLoaded() {
        return waitVisible(inventoryContainer).isDisplayed()
                && "Products".equalsIgnoreCase(textOf(title));
    }

    public String getTitle() {
        return textOf(title);
    }

    public InventoryPage addBackpackToCart() {
        click(addBackpack);
        return this;
    }

    public int getCartCount() {
        return Integer.parseInt(textOf(cartBadge));
    }
}
