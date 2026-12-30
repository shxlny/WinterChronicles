package winterchronicles;

import cpw.mods.fml.relauncher.ReflectionHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.resources.IResourceManagerReloadListener;
import net.minecraft.util.ResourceLocation;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

/** Apply our Russian alphabet to the active Unicode page, preserving all other letters. */
final class CyrillicFont implements IResourceManagerReloadListener {
    private static final ResourceLocation PAGE = new ResourceLocation("minecraft", "textures/font/unicode_page_04.png");
    private DynamicTexture texture;

    @Override
    public void func_110549_a(IResourceManager resources) {
        Minecraft client = Minecraft.func_71410_x();
        try (InputStream source = resources.func_110536_a(PAGE).func_110527_b()) {
            BufferedImage page = ImageIO.read(source);
            if (page == null || page.getWidth() != 256 || page.getHeight() != 256) return;
            byte[] widths = ReflectionHelper.getPrivateValue(FontRenderer.class, client.field_71466_p,
                    "field_78287_e", "glyphWidth", "e");
            BufferedImage atlas = new BufferedImage(256, 256, BufferedImage.TYPE_INT_ARGB);
            atlas.setRGB(0, 0, 256, 256, page.getRGB(0, 0, 256, 256, null, 0, 256), 0, 256);
            draw(atlas, widths);
            if (texture == null) texture = new DynamicTexture(256, 256);
            atlas.getRGB(0, 0, 256, 256, texture.func_110565_c(), 0, 256);
            texture.func_110564_a();
            client.func_110434_K().func_110579_a(PAGE, texture);
        } catch (IOException | ReflectionHelper.UnableToFindFieldException error) {
            System.err.println("WinterChronicles: Cyrillic font unavailable: " + error);
        }
    }

    static void draw(BufferedImage page, byte[] widths) throws IOException {
        try (BufferedReader input = new BufferedReader(new InputStreamReader(
                CyrillicFont.class.getResourceAsStream("/wc-cyrillic.txt"), StandardCharsets.UTF_8))) {
            String row;
            while ((row = input.readLine()) != null) {
                String[] glyph = row.split(" ");
                char letter = glyph[0].charAt(0);
                int width = Integer.parseInt(glyph[1]);
                int left = (letter & 15) * 16;
                int top = ((letter >> 4) & 15) * 16;
                // In 1.7.10 a right bound above 7 measures as a full CJK cell.
                // Fit eight texels so the advance and the word-wrap width both equal five.
                widths[letter] = 7;
                for (int y = 0; y < 16; y++) {
                    int bits = Integer.parseInt(glyph[2 + y / 2], 16);
                    for (int x = 0; x < 16; x++) {
                        int column = ((2 * x + 1) * width) / 16;
                        int mask = x < 8 ? 1 << (width - 1 - column) : 0;
                        page.setRGB(left + x, top + y, (bits & mask) == 0 ? 0 : 0xffffffff);
                    }
                }
            }
        }
    }
}
