package winterchronicles;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.SidedProxy;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.world.World;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Random;

@Mod(modid="winterchronicles", name="WinterChronicles", version="0.6.0", acceptedMinecraftVersions="[1.7.10]",
        dependencies="required-after:IC2;required-after:Thaumcraft")
public final class WinterChronicles {
    private static final Gift GIFT = new Gift();
    private final AdventCalendar calendar = new AdventCalendar(this);

    @SidedProxy(clientSide = "winterchronicles.CalendarClientGui", serverSide = "winterchronicles.AdventCalendar$ServerGui")
    public static AdventCalendar.ServerGui calendarGui;

    @Mod.EventHandler
    public void init(FMLPreInitializationEvent event) {
        GameRegistry.registerItem(GIFT, "gift");
        GameRegistry.registerItem(calendar, "advent_calendar");
        FestiveBlocks.register();
        NetworkRegistry.INSTANCE.registerGuiHandler(this, calendarGui);
        GameRegistry.registerWorldGenerator(new SnowCover(), Integer.MAX_VALUE);
        ResearchProgress.initialize();
        FMLCommonHandler.instance().bus().register(this);
    }

    @Mod.EventHandler
    public void recipes(FMLPostInitializationEvent event) {
        FestiveBlocks.recipes();
        calendar.registerRecipe();
        FestiveResearch.register();
        calendarGui.installFont();
    }

    private static void give(EntityPlayer player, ItemStack stack) {
        if (!player.field_71071_by.func_70441_a(stack)) {
            player.func_71019_a(stack, false);
        }
    }

    public static final class Gift extends Item {
        public Gift() {
            func_77655_b("winterchronicles.gift");
            func_111206_d("winterchronicles:gift");
            func_77625_d(16);
        }

        @Override
        public ItemStack func_77659_a(ItemStack stack, World world, EntityPlayer player) {
            if (world.field_72995_K || stack.field_77994_a < 1) return stack;
            Random random = world.field_73012_v;
            int roll = random.nextInt(100);
            String loot = roll < 40 ? "cookie" : roll < 65 ? "snowball" :
                          roll < 85 ? "glowstone_dust" : roll < 97 ? "iron_ingot" : "emerald";
            int count = roll < 65 ? 4 : roll < 85 ? 2 : 1;
            Item reward = GameRegistry.findItem("minecraft", loot);
            if (reward == null) return stack;
            give(player, new ItemStack(reward, count));
            stack.field_77994_a--;
            world.func_72956_a(player, "random.levelup", 0.5F, 1.4F);
            return stack;
        }
    }

    @SubscribeEvent
    public void login(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.player instanceof EntityPlayerMP)) return;
        EntityPlayerMP player = (EntityPlayerMP) event.player;
        NBTTagCompound data = AdventCalendar.playerData(player);
        NBTTagCompound saved = data.func_74775_l("PlayerPersisted");
        int today = (int) LocalDate.now(ZoneOffset.UTC).toEpochDay();
        int day = CalendarRule.next(saved.func_74762_e("wcDay"), saved.func_74762_e("wcDate"), today);
        if (day == 0) return;
        saved.func_74768_a("wcDay", day);
        saved.func_74768_a("wcDate", today);
        data.func_74782_a("PlayerPersisted", saved);
        give(player, new ItemStack(GIFT, CalendarRule.giftCount(day)));
        if (player.field_71135_a != null) {
            player.func_145747_a(new ChatComponentTranslation("wc.calendar.login", day, CalendarRule.LAST_DAY));
        }
    }

    @SubscribeEvent
    public void winter(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof EntityPlayerMP)) return;
        EntityPlayerMP player = (EntityPlayerMP) event.player;
        World world = player.field_70170_p;
        if (player.field_70173_aa % 60 == 0) {
            ResearchProgress.sync(player);
            FairProgress.sync(player);
        }
        if (player.field_71135_a == null || player.field_70173_aa % 12000 != 0 || !player.func_70089_S() ||
            world.field_73012_v.nextInt(3) != 0) return;
        if (world.field_73012_v.nextBoolean()) {
            player.func_145747_a(new ChatComponentText("§bСнежный переполох! Лови снежки."));
            give(player, new ItemStack(GameRegistry.findItem("minecraft", "snowball"), 8));
        } else {
            player.func_145747_a(new ChatComponentText("§6Запах корицы… Время пить чай!"));
            give(player, new ItemStack(GameRegistry.findItem("minecraft", "cookie"), 3));
        }
        world.func_72956_a(player, "random.orb", 0.4F, 1.2F);
    }
}
