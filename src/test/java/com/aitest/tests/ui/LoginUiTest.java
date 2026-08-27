package com.aitest.tests.ui;

import com.aitest.base.BaseUiTest;
import com.aitest.pages.InventoryPage;
import com.aitest.pages.LoginPage;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * UI regression — SauceDemo login & cart via Page Object Model.
 */
public class LoginUiTest extends BaseUiTest {

    @Test(description = "Valid user can login and see Products page", groups = {"smoke", "ui"})
    public void validLogin_shouldOpenInventory() {
        step("Open SauceDemo and login as standard_user");
        InventoryPage inventory = new LoginPage()
                .open()
                .loginAs("standard_user", "secret_sauce");

        Assert.assertTrue(inventory.isLoaded(), "Inventory page should be visible after login");
        Assert.assertEquals(inventory.getTitle(), "Products");
    }

    @Test(description = "Locked-out user sees an error banner", groups = {"ui"})
    public void lockedOutUser_shouldSeeError() {
        step("Attempt login with locked_out_user");
        LoginPage login = new LoginPage()
                .open()
                .loginExpectingFailure("locked_out_user", "secret_sauce");

        String error = login.getErrorMessage();
        Assert.assertTrue(error.toLowerCase().contains("locked out"),
                "Expected locked-out message, got: " + error);
    }

    @Test(description = "Logged-in user can add an item to cart", groups = {"smoke", "ui"})
    public void addToCart_shouldUpdateBadge() {
        step("Login and add Sauce Labs Backpack");
        InventoryPage inventory = new LoginPage()
                .open()
                .loginAs("standard_user", "secret_sauce")
                .addBackpackToCart();

        Assert.assertEquals(inventory.getCartCount(), 1, "Cart badge should show 1 item");
    }
}
