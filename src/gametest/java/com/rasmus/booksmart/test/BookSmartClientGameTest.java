package com.rasmus.booksmart.test;

import com.mojang.blaze3d.platform.InputConstants;
import com.rasmus.booksmart.BookSmart;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.world.inventory.RecipeBookType;
import net.minecraft.world.item.Items;

/** The mode strip shows below the recipe book, a placed recipe is remembered and a shift-click crafts it. */
public class BookSmartClientGameTest implements FabricClientGameTest {

    /** The screen opened last; Minecraft's own getter differs between versions. */
    private static Screen screen;

    @Override
    public void runTest(ClientGameTestContext context) {
        ScreenEvents.AFTER_INIT.register((client, opened, width, height) -> screen = opened);
        try (TestSingleplayerContext world = context.worldBuilder().create()) {
            world.getServer().runCommand("gamemode survival @p");
            world.getServer().runCommand("give @p oak_log 8");
            world.getServer().runCommand("recipe give @p oak_planks");
            context.waitTicks(20);
            context.runOnClient(client -> {
                client.player.getRecipeBook().setOpen(RecipeBookType.CRAFTING, true);
                client.player.getRecipeBook().setFiltering(RecipeBookType.CRAFTING, true);
            });
            context.getInput().pressKey(InputConstants.KEY_E);
            context.waitForScreen(InventoryScreen.class);
            context.waitTicks(20);
            context.takeScreenshot("booksmart-open");

            // The book shows only what eight logs can become: planks and oak wood, in either order.
            pointAtFirstRecipe(context);
            context.getInput().pressMouse(InputConstants.MOUSE_BUTTON_LEFT);
            context.waitTicks(20);
            context.takeScreenshot("booksmart-placed");
            check(BookSmart.stickyRecipe != null, "a placed recipe must be remembered");

            context.getInput().holdKey(InputConstants.KEY_LSHIFT);
            shiftClick(context);
            context.waitTicks(60);
            context.getInput().releaseKey(InputConstants.KEY_LSHIFT);
            context.takeScreenshot("booksmart-crafted");
            check(context.computeOnClient(client -> client.player.getInventory().countItem(Items.OAK_PLANKS) == 32
                            || client.player.getInventory().countItem(Items.OAK_WOOD) == 6),
                    "a shift-click must craft the recipe from all eight logs");
            context.getInput().pressKey(InputConstants.KEY_ESCAPE);
            context.waitTicks(5);
        }
    }

    /** The first button of the book's page, by vanilla's layout. */
    private static double[] firstRecipe(ClientGameTestContext context) {
        return context.computeOnClient(client -> {
            var window = client.getWindow();
            int x = (window.getGuiScaledWidth() - 147) / 2 - 86 + 11 + 12;
            int y = (window.getGuiScaledHeight() - 166) / 2 + 31 + 12;
            double scale = window.getScreenWidth() / (double) window.getGuiScaledWidth();
            return new double[] {x * scale, y * scale};
        });
    }

    private static void pointAtFirstRecipe(ClientGameTestContext context) {
        double[] pos = firstRecipe(context);
        context.getInput().setCursorPos(pos[0], pos[1]);
        context.waitTicks(2);
    }

    /** The test's own mouse sends no modifier keys, so the click is handed to the screen with shift set. */
    private static void shiftClick(ClientGameTestContext context) {
        double[] pos = firstRecipe(context);
        context.runOnClient(client -> {
            double scale = client.getWindow().getScreenWidth() / (double) client.getWindow().getGuiScaledWidth();
            var event = new MouseButtonEvent(pos[0] / scale, pos[1] / scale,
                    new MouseButtonInfo(InputConstants.MOUSE_BUTTON_LEFT, InputConstants.MOD_SHIFT));
            screen.mouseClicked(event, false);
        });
    }

    private static void check(boolean ok, String message) {
        if (!ok) {
            throw new AssertionError(message);
        }
    }
}
