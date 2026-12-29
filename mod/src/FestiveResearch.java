package winterchronicles;

import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import thaumcraft.api.ThaumcraftApi;
import thaumcraft.api.aspects.Aspect;
import thaumcraft.api.aspects.AspectList;
import thaumcraft.api.crafting.IArcaneRecipe;
import thaumcraft.api.crafting.InfusionRecipe;
import thaumcraft.api.research.ResearchCategories;
import thaumcraft.api.research.ResearchItem;
import thaumcraft.api.research.ResearchPage;

final class FestiveResearch {
    private static final String CATEGORY = "WINTERCHRONICLES";
    private static final String STAR = "WC_FROST_STAR";
    private static final String AURORA = "WC_AURORA_LANTERN";

    private FestiveResearch() {
    }

    static void register() {
        ResearchCategories.registerCategory(CATEGORY,
                new ResourceLocation("winterchronicles:textures/items/calendar.png"),
                new ResourceLocation("winterchronicles:textures/gui/research_winter.png"));
        ItemStack star = new ItemStack(FestiveBlocks.star);
        IArcaneRecipe stars = ThaumcraftApi.addArcaneCraftingRecipe(STAR, new ItemStack(FestiveBlocks.star, 2),
                new AspectList().add(Aspect.AIR, 5).add(Aspect.ORDER, 5),
                " g ", "gsg", " g ", 'g', GameRegistry.findItem("minecraft", "glowstone_dust"),
                's', GameRegistry.findItem("minecraft", "snowball"));
        new ResearchItem(STAR, CATEGORY, new AspectList().add(Aspect.LIGHT, 2).add(Aspect.COLD, 2), 0, 0, 1, star)
                .setParentsHidden("NITOR")
                .setSecondary()
                .setRound()
                .setPages(new ResearchPage("wc.research.star.page"), new ResearchPage(stars))
                .registerResearchItem();
        ItemStack lantern = new ItemStack(FestiveBlocks.lantern);
        ItemStack glass = new ItemStack(GameRegistry.findBlock("minecraft", "glass"));
        ItemStack gold = new ItemStack(Items.field_151043_k);
        InfusionRecipe light = ThaumcraftApi.addInfusionCraftingRecipe(AURORA, lantern, 1,
                new AspectList().add(Aspect.LIGHT, 8).add(Aspect.COLD, 4), star,
                new ItemStack[]{glass, gold, glass.func_77946_l(), gold.func_77946_l()});
        new ResearchItem(AURORA, CATEGORY, new AspectList().add(Aspect.LIGHT, 3).add(Aspect.MAGIC, 2), 2, 0, 2, lantern)
                .setParents(STAR)
                .setParentsHidden("INFUSION")
                .setPages(new ResearchPage("wc.research.aurora.page"), new ResearchPage(light))
                .registerResearchItem();
        ThaumcraftApi.registerObjectTag(star, new AspectList().add(Aspect.LIGHT, 2).add(Aspect.COLD, 1));
        ThaumcraftApi.registerObjectTag(lantern, new AspectList().add(Aspect.LIGHT, 4).add(Aspect.COLD, 2));
    }
}
