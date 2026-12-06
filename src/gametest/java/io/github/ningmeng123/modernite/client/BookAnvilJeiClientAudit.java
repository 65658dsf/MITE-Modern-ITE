package io.github.ningmeng123.modernite.client;

import com.google.gson.JsonObject;
import io.github.ningmeng123.mite.enchantment.R196BookAnvil;
import io.github.ningmeng123.mite.registry.MiteTools;
import java.util.Optional;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.neoforged.fml.ModList;

/** Compare published JEI recipes with actual source anvil plans, including ITE applicability. @author NingMeng123 */
final class BookAnvilJeiClientAudit {
    static JsonObject capture(Minecraft mc) throws Exception {
        JsonObject result = new JsonObject();
        if (!ModList.get().isLoaded("jei")) throw new IllegalStateException("JEI is required for the book recipe audit");
        var optional = (Optional<?>)Class.forName("mezz.jei.common.Internal").getMethod("getOptionalJeiRuntime").invoke(null);
        IJeiRuntime runtime = (IJeiRuntime)optional.orElseThrow();
        var recipes = runtime.getRecipeManager().createRecipeLookup(RecipeTypes.ANVIL).get().toList();
        int verified = 0;
        for (var item : new net.minecraft.world.item.Item[]{MiteTools.get("mithril_war_hammer"), Items.WOODEN_SWORD,
                Items.LEATHER_CHESTPLATE, Items.IRON_CHESTPLATE}) {
            ItemStack input = new ItemStack(item);
            for (var enchantment : mc.level.registryAccess().registryOrThrow(Registries.ENCHANTMENT).holders().toList()) {
                ItemStack book = new ItemStack(Items.ENCHANTED_BOOK); book.enchant(enchantment, 1);
                var plan = R196BookAnvil.plan(input, book);
                if (plan == null || !plan.allowed() || plan.output().isEmpty()) continue;
                boolean shown = recipes.stream().anyMatch(recipe -> recipe.getLeftInputs().stream().anyMatch(stack -> stack.is(item))
                        && recipe.getRightInputs().stream().anyMatch(stack -> EnchantmentHelper.getEnchantmentsForCrafting(stack).getLevel(enchantment) > 0)
                        && recipe.getOutputs().stream().anyMatch(stack -> stack.is(item) && EnchantmentHelper.getEnchantmentsForCrafting(stack).getLevel(enchantment) > 0));
                if (!shown) throw new IllegalStateException("JEI omitted a valid book application: " + item + " / " + enchantment.key());
                verified++;
            }
        }
        if (verified < 15) throw new IllegalStateException("Insufficient source/extension book coverage: " + verified);
        result.addProperty("status", "passed"); result.addProperty("verified_item_enchantment_pairs", verified);
        return result;
    }
}
