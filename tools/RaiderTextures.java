import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.Random;

import javax.imageio.ImageIO;

/**
 * Draws the clothes of the illagers and the gear of the ravager for the seven villager styles, two looks for each. The
 * faces and the cut come from the 26.4 illager textures, the costumes from the 26.4 villager types. Skin and fur stay as
 * they are. Run it from the project folder: {@code java tools/RaiderTextures.java}.
 */
public class RaiderTextures {

    private static final String DIR = "src/main/resources/assets/villagertradesbackport/textures/entity/";

    /** Ramps from dark to light: the coat, the clothes below it, leather and hems, and the metal of the ravager. */
    private record Outfit(String style, int look, int[] coat, int[] under, int[] leather, int[] trim, int[] metal,
        Pattern pattern) {}

    private enum Pattern { STRIPES, SPOTS, ZIGZAG, FUR, PLAIN, CHECK }

    private static final int[] IRON = { 0x3E5A5C, 0x5F8586, 0x93B0AF, 0xC9D8D5 };
    private static final int[] BRONZE = { 0x4E3216, 0x7C5325, 0xB07F3C, 0xE0B768 };
    private static final int[] GOLD = { 0x6E4A10, 0xA97A1C, 0xDDB23A, 0xFBE58A };
    private static final int[] BLACK_IRON = { 0x1E2124, 0x33383D, 0x525A61, 0x7E8890 };
    private static final int[] BONE = { 0x6E6350, 0x9B8D73, 0xC9BC9E, 0xEDE5CE };

    private static final Outfit[] OUTFITS = {
        new Outfit("plains", 2, ramp(0x18261A, 0x2C4630, 0x446848, 0x5F875F), ramp(0x2A2018, 0x4A3828, 0x6E563E),
            ramp(0x1D1712, 0x3A2C20, 0x5C4632), ramp(0x5A4A20, 0x8C7434, 0xC0A450), BRONZE, Pattern.CHECK),
        new Outfit("desert", 1, ramp(0x8A6638, 0xB98E54, 0xDDB77C, 0xF3DAAA), ramp(0x0C2318, 0x17402A, 0x265E3C),
            ramp(0x4A2712, 0x74401E, 0x9C5C2C), ramp(0x8E3208, 0xD65A0C, 0xF98A24), GOLD, Pattern.STRIPES),
        new Outfit("desert", 2, ramp(0x142048, 0x22397A, 0x3557A6, 0x5A80C8), ramp(0x7A6444, 0xB09670, 0xDCC8A2),
            ramp(0x33231A, 0x5A3E2C, 0x80604A), ramp(0xA89878, 0xD8CCB0, 0xF6F0E0), BRONZE, Pattern.ZIGZAG),
        new Outfit("jungle", 1, ramp(0x2A1810, 0x46291A, 0x663E26, 0x8A5A38), ramp(0x1E3814, 0x33591F, 0x4F7E2E),
            ramp(0x24150C, 0x40281A, 0x5E3E28), ramp(0x9A6A14, 0xD49C24, 0xF6CE4A), BONE, Pattern.SPOTS),
        new Outfit("jungle", 2, ramp(0x16301A, 0x25502A, 0x3B743C, 0x5C9A52), ramp(0x5A3E1C, 0x8A6430, 0xB88C4A),
            ramp(0x2C1C10, 0x4C3420, 0x6E5034), ramp(0x9A2A10, 0xD2481C, 0xF07A34), BRONZE, Pattern.ZIGZAG),
        new Outfit("savanna", 1, ramp(0x4A0F18, 0x7C1A22, 0xAE2A2C, 0xD04A3C), ramp(0x7A6850, 0xAE9C80, 0xD8CAB0),
            ramp(0x33220F, 0x5A3E1C, 0x82602E), ramp(0x8A6410, 0xC89A22, 0xF2D050), GOLD, Pattern.STRIPES),
        new Outfit("savanna", 2, ramp(0x7A3A08, 0xB05E12, 0xDC8A26, 0xF4B454), ramp(0x33201A, 0x57382C, 0x7E5844),
            ramp(0x2A1A10, 0x4A3020, 0x6C4A32), ramp(0x0E4A50, 0x1C7C80, 0x44B4B0), BONE, Pattern.ZIGZAG),
        new Outfit("snow", 1, ramp(0x21484E, 0x37686C, 0x558C8C, 0x7CB0AA), ramp(0x2A1C14, 0x4A3224, 0x6E4E38),
            ramp(0x2E1A10, 0x502E1C, 0x74482E), ramp(0xA89C80, 0xD2C8AC, 0xF2ECD8), IRON, Pattern.FUR),
        new Outfit("snow", 2, ramp(0x8E9296, 0xB2B8BC, 0xD2D8DA, 0xF0F4F4), ramp(0x1C2A4C, 0x2E4474, 0x4A66A0),
            ramp(0x262A30, 0x434A54, 0x666F7C), ramp(0x7E1C20, 0xB4302E, 0xDC5648), IRON, Pattern.ZIGZAG),
        new Outfit("swamp", 1, ramp(0x261834, 0x3E2A52, 0x5A3F74, 0x7C5E98), ramp(0x121214, 0x232326, 0x3A3A3E),
            ramp(0x1E1812, 0x3A3024, 0x5A4C3A), ramp(0x33501C, 0x527A2C, 0x7CA848), BLACK_IRON, Pattern.PLAIN),
        new Outfit("swamp", 2, ramp(0x2C2C16, 0x4A4A24, 0x6C6A36, 0x908C50), ramp(0x263840, 0x3E5660, 0x5E7A82),
            ramp(0x2A1E14, 0x483626, 0x6A523C), ramp(0x7A5A2E, 0xAC8648, 0xD6B470), BRONZE, Pattern.CHECK),
        new Outfit("taiga", 1, ramp(0x33201A, 0x54362A, 0x7A523C, 0xA07656), ramp(0x101012, 0x1E1F22, 0x34363A),
            ramp(0x20140E, 0x3C281C, 0x5C402E), ramp(0xAC9C78, 0xD8CCA6, 0xF4EED0), IRON, Pattern.FUR),
        new Outfit("taiga", 2, ramp(0x5A1414, 0x842020, 0xAC3430, 0xC85A4C), ramp(0x1E3024, 0x34503C, 0x507458),
            ramp(0x2A1C12, 0x4A3422, 0x6C5036), ramp(0x4C4A48, 0x7A7672, 0xAAA49C), BLACK_IRON, Pattern.CHECK) };

    private static int[] ramp(int... colors) {
        return colors;
    }

    public static void main(String[] args) throws Exception {
        for (Outfit outfit : OUTFITS) {
            for (String role : new String[] { "pillager", "vindicator", "evoker" }) save(illager(role, outfit), role, outfit);
            save(ravager(outfit), "ravager", outfit);
        }
    }

    private static void save(BufferedImage image, String role, Outfit outfit) throws Exception {
        String name = (outfit.style.equals("plains") ? "" : outfit.style + "_") + role + (outfit.look == 2 ? "_2" : "");
        ImageIO.write(image, "png", new File(DIR + "illager/" + name + ".png"));
    }

    private static BufferedImage read(String name) throws Exception {
        BufferedImage in = ImageIO.read(new File(DIR + name + ".png"));
        BufferedImage out = new BufferedImage(in.getWidth(), in.getHeight(), BufferedImage.TYPE_INT_ARGB);
        for (int x = 0; x < in.getWidth(); x++) for (int y = 0; y < in.getHeight(); y++) out.setRGB(x, y, in.getRGB(x, y));
        return out;
    }

    // ---- illagers ----

    private static BufferedImage illager(String role, Outfit outfit) throws Exception {
        BufferedImage image = read("illager/" + role);
        BufferedImage costume = read("villager/type/" + outfit.style);
        for (int x = 0; x < 64; x++) for (int y = 18; y < 64; y++) image.setRGB(x, y, dress(image.getRGB(x, y), role, outfit));
        boolean pillager = role.equals("pillager");
        // Trousers for everybody, the shirt too; the coat only for pillagers, the others keep the cut of their own.
        wear(image, costume, outfit, 0, 22, 16, 16);
        if (!role.equals("evoker")) wear(image, costume, outfit, 16, 20, 28, 18);
        if (pillager) {
            wear(image, costume, outfit, 0, 38, 28, 26);
            wear(image, costume, outfit, 44, 22, 16, 12);
            wear(image, costume, outfit, 40, 38, 24, 8);
            // The sleeve of the crossed arms again on the hanging ones.
            for (int x = 0; x < 16; x++) for (int y = 0; y < 12; y++) {
                int color = costume.getRGB(44 + x, 22 + y);
                if (color >>> 24 > 128) image.setRGB(40 + x, 46 + y, tint(color, outfit));
            }
        }
        if (role.equals("vindicator")) {
            hem(image, outfit, 0, 38, 8, 20, 6);
            weave(image, outfit, 0, 44, 28, 3);
            weave(image, outfit, 44, 26, 16, 3);
            weave(image, outfit, 40, 50, 16, 3);
        } else if (role.equals("evoker")) {
            weave(image, outfit, 0, 56, 28, 4);
        }
        if (role.equals("evoker")) {
            if (outfit.look == 1) hood(image, outfit);
            else hat(image, costume, outfit);
        } else if (pillager == (outfit.look == 1)) {
            hat(image, costume, outfit);
        } else if (pillager) {
            mask(image, outfit);
        } else {
            band(image, outfit);
        }
        return image;
    }

    /** Skin and gold stay; every cloth of the original gets a ramp of the outfit with the same shading. */
    private static int dress(int color, String role, Outfit outfit) {
        if (color >>> 24 < 128) return color;
        float[] hsb = hsb(color);
        double light = light(color);
        float hue = hsb[0] * 360;
        if (hsb[1] < 0.13F && light > 118) return color;
        if (role.equals("evoker")) {
            if (hue > 35 && hue < 65 && hsb[1] > 0.3F && light > 80) return shade(outfit.trim, (light - 80) / 140);
            return light < 48 ? shade(outfit.coat, 0.36 + (light - 27) * 0.05) : shade(outfit.under, (light - 40) / 60);
        }
        if (hue > 140 && hue < 220 && hsb[1] > 0.2F) return light > 130 ? color : shade(outfit.under, light / 110);
        if ((hue > 320 || hue < 12) && hsb[1] > 0.25F) return shade(outfit.coat, light / 65);
        if (hue >= 12 && hue < 45 && hsb[1] > 0.4F) return shade(outfit.trim, light / 95);
        return role.equals("vindicator") ? shade(outfit.coat, 0.45 + (light - 57) * 0.045) : shade(outfit.leather, light / 85);
    }

    private static void wear(BufferedImage image, BufferedImage costume, Outfit outfit, int u, int v, int width, int height) {
        for (int x = u; x < u + width; x++) for (int y = v; y < v + height; y++) {
            int color = costume.getRGB(x, y);
            if (color >>> 24 > 128) image.setRGB(x, y, tint(color, outfit));
        }
    }

    /** The first look wears the costume of the villagers, the second one the same cut in its own colours. */
    private static int tint(int color, Outfit outfit) {
        if (outfit.look == 1) return color;
        float[] hsb = hsb(color);
        double light = light(color) / 255;
        float hue = hsb[0] * 360;
        switch (outfit.style) {
            case "desert":
                if (hue < 28 && hsb[1] > 0.7F) return shade(outfit.trim, light * 1.9);
                return hue > 100 ? shade(outfit.under, light * 3.2) : shade(outfit.coat, (light - 0.45) * 1.9);
            case "jungle":
                if (hue > 70) return shade(outfit.trim, light * 1.8);
                return light > 0.45 ? shade(outfit.under, light * 1.2) : shade(outfit.coat, light * 3);
            case "savanna":
                if (hue > 325 || hue < 14) return shade(outfit.coat, light * 2.6);
                return hue > 50 && hsb[1] > 0.4F ? shade(outfit.trim, light * 2) : shade(outfit.under, light * 1.3);
            case "snow":
                if (hue > 150) return shade(outfit.under, light * 1.9);
                return light > 0.5 ? shade(outfit.coat, (light - 0.4) * 1.9) : shade(outfit.leather, light * 3);
            case "swamp":
                if (hue > 60 && hue < 160 || hue < 20 && hsb[1] > 0.7F) return shade(outfit.trim, light * 1.7);
                return hue > 200 && hsb[1] > 0.2F ? shade(outfit.coat, light * 3.4) : shade(outfit.under, light * 3);
            case "taiga":
                if (light > 0.6) return shade(outfit.trim, (light - 0.5) * 2.2);
                return hsb[1] < 0.25F ? shade(outfit.leather, light * 5) : shade(outfit.coat, light * 2.4);
            default:
                return hsb[1] < 0.3F ? shade(outfit.coat, light * 2.2) : shade(outfit.under, light * 2.2);
        }
    }

    /** The hat of the costume; people without one wear a cap. */
    private static void hat(BufferedImage image, BufferedImage costume, Outfit outfit) {
        if (outfit.style.equals("plains") || outfit.style.equals("jungle")) {
            cap(image, outfit);
            return;
        }
        // The turban of the desert is painted on the head itself, the swamp has mud there.
        if (outfit.style.equals("desert")) wear(image, costume, outfit, 0, 0, 32, 18);
        wear(image, costume, outfit, 32, 0, 32, 18);
    }

    private static void cap(BufferedImage image, Outfit outfit) {
        Random random = new Random(outfit.style.hashCode() + outfit.look);
        for (int x = 40; x < 48; x++) for (int y = 0; y < 8; y++) image.setRGB(x, y, cloth(outfit, x, y, random));
        for (int x = 32; x < 64; x++) for (int y = 8; y < 12; y++) {
            image.setRGB(x, y, y == 11 ? shade(outfit.trim, 0.4 + random.nextDouble() * 0.4) : cloth(outfit, x, y, random));
        }
        // It hangs down in the neck.
        for (int x = 57; x < 63; x++) for (int y = 12; y < 15; y++) image.setRGB(x, y, cloth(outfit, x, y, random));
    }

    /** A headband with a knot. */
    private static void band(BufferedImage image, Outfit outfit) {
        Random random = new Random(outfit.style.hashCode() * 3 + outfit.look);
        for (int x = 32; x < 64; x++) for (int y = 9; y < 12; y++) {
            boolean mark = y == 10 && x % 4 == 1;
            image.setRGB(x, y, mark ? shade(outfit.trim, 0.9) : shade(outfit.coat, 0.35 + (11 - y) * 0.2 + random.nextDouble() * 0.15));
        }
        for (int y = 12; y < 17; y++) {
            image.setRGB(59, y, shade(outfit.coat, 0.6));
            if (y < 15) image.setRGB(61, y, shade(outfit.coat, 0.45));
        }
    }

    /** A scarf over the mouth. */
    private static void mask(BufferedImage image, Outfit outfit) {
        Random random = new Random(outfit.style.hashCode() * 5 + outfit.look);
        for (int x = 32; x < 64; x++) {
            boolean face = x >= 40 && x < 48;
            for (int y = face ? 15 : 14; y < 18; y++) image.setRGB(x, y, cloth(outfit, x, y, random));
            if (!face) image.setRGB(x, 13, shade(outfit.trim, 0.5 + random.nextDouble() * 0.3));
        }
        // The nose sticks out of it. A kerchief covers the top of the head.
        for (int x = 40; x < 48; x++) for (int y = 0; y < 8; y++) image.setRGB(x, y, cloth(outfit, x, y, random));
        for (int x = 32; x < 64; x++) for (int y = 8; y < 10; y++) image.setRGB(x, y, cloth(outfit, x, y, random));
    }

    /** The hood of a robe with a seam in the colour of its hems. */
    private static void hood(BufferedImage image, Outfit outfit) {
        Random random = new Random(outfit.style.hashCode() * 7 + outfit.look);
        for (int x = 40; x < 48; x++) for (int y = 0; y < 8; y++) image.setRGB(x, y, shade(outfit.coat, 0.3 + random.nextDouble() * 0.2));
        for (int x = 32; x < 64; x++) for (int y = 8; y < 18; y++) {
            boolean front = x >= 40 && x < 48;
            if (front && y > 9 && x > 40 && x < 47) continue;
            boolean seam = front && (y == 9 || x == 40 || x == 47) && y > 8;
            image.setRGB(x, y, seam ? shade(outfit.trim, 0.45 + random.nextDouble() * 0.4)
                : shade(outfit.coat, 0.18 + (17 - y) * 0.02 + random.nextDouble() * 0.18));
        }
    }

    /** A band with the pattern of the place around a coat or its sleeves; what is open or golden stays. */
    private static void weave(BufferedImage image, Outfit outfit, int u, int v, int width, int height) {
        Random random = new Random(outfit.style.hashCode() * 13 + outfit.look);
        for (int x = u; x < u + width; x++) for (int y = v; y < v + height; y++) {
            int color = image.getRGB(x, y);
            float[] hsb = hsb(color);
            boolean skin = hsb[1] < 0.13F && hsb[2] > 0.45F && hsb[2] < 0.72F;
            if (color >>> 24 < 128 || skin) continue;
            image.setRGB(x, y, y == v + height - 1 ? shade(outfit.trim, 0.3 + (x % 3) * 0.12) : cloth(outfit, x, y, random));
        }
    }

    /** A coloured hem at the lower end of a long coat. */
    private static void hem(BufferedImage image, Outfit outfit, int u, int v, int width, int height, int depth) {
        for (int x = u; x < u + 2 * (width + depth); x++) for (int y = v + depth + height - 1; y > v + depth + 4; y--) {
            if (image.getRGB(x, y) >>> 24 < 128) continue;
            image.setRGB(x, y, shade(outfit.trim, 0.35 + (x * 7 % 5) * 0.12));
            break;
        }
    }

    private static int cloth(Outfit outfit, int x, int y, Random random) {
        double noise = random.nextDouble() * 0.16;
        switch (outfit.pattern) {
            case STRIPES:
                return y % 4 == 1 ? shade(outfit.trim, 0.5 + noise) : shade(outfit.coat, 0.5 + noise);
            case SPOTS:
                return (x * 5 + y * 3) % 7 == 0 ? shade(outfit.leather, noise) : shade(outfit.trim, 0.55 + noise * 1.5);
            case ZIGZAG:
                return (y + Math.abs(x % 6 - 3)) % 6 == 0 ? shade(outfit.trim, 0.7 + noise) : shade(outfit.coat, 0.45 + noise);
            case FUR:
                return shade(outfit.trim, 0.35 + random.nextDouble() * 0.6);
            case CHECK:
                return shade(outfit.coat, 0.3 + (x % 4 < 2 ? 0.22 : 0) + (y % 4 < 2 ? 0.22 : 0) + noise * 0.6);
            default:
                return shade(outfit.coat, 0.4 + noise * 1.6);
        }
    }

    // ---- ravager ----

    /** Only its gear differs: metal, saddle, a blanket on the back, a cloth on the forehead and bandages. */
    private static BufferedImage ravager(Outfit outfit) throws Exception {
        BufferedImage image = read("illager/ravager");
        Random random = new Random(outfit.style.hashCode() * 11 + outfit.look);
        boolean[][] gear = new boolean[128][128];
        for (int x = 0; x < 128; x++) for (int y = 0; y < 128; y++) {
            int color = image.getRGB(x, y);
            if (color >>> 24 < 128) continue;
            float[] hsb = hsb(color);
            float hue = hsb[0] * 360;
            double light = light(color);
            if (hue > 150 && hue < 200 && hsb[1] > 0.07F && (x > 64 || y > 55) || light > 170 && y > 36) {
                image.setRGB(x, y, shade(outfit.metal, (light - 60) / 140));
                gear[x][y] = true;
            } else if (hsb[1] > 0.6F && hue < 30 && y > 60) {
                image.setRGB(x, y, shade(outfit.trim, (light - 50) / 80));
                gear[x][y] = true;
            }
        }
        // Top of the shoulders and of the rump with both flanks.
        blanket(image, gear, outfit, random, 54, 75, 14, 16, 0, 54);
        blanket(image, gear, outfit, random, 48, 109, 12, 13, 0, 48);
        // The top of the head and the forehead above the eyes.
        for (int x = 18; x < 30; x++) for (int y = 3; y < 24; y++) {
            boolean edge = x == 18 || x == 29;
            int end = 21 + (x % 2 == 0 ? 2 : 0) - Math.abs(x - 23) / 3;
            if (y > end) continue;
            image.setRGB(x, y, edge || y == end || y == 3 ? shade(outfit.trim, 0.4 + random.nextDouble() * 0.4) : cloth(outfit, x, y, random));
        }
        for (int u : new int[] { 64, 96 }) for (int x = u; x < u + 32; x++) for (int y = 27; y < 33; y++) {
            if (!gear[x][y]) image.setRGB(x, y, (x + y) % 5 == 0 ? shade(outfit.leather, 0.3) : shade(outfit.leather, 0.6 + random.nextDouble() * 0.3));
        }
        return image;
    }

    /** The flanks lie to both sides of the net: the right one begins at {@code right}, the left one ends at {@code left}. */
    private static void blanket(BufferedImage image, boolean[][] gear, Outfit outfit, Random random, int u, int v,
        int width, int height, int right, int left) {
        for (int y = v + 1; y < v + height - 1; y++) {
            boolean border = y == v + 1 || y == v + height - 2;
            for (int x = 0; x < width; x++) paint(image, gear, u + x, y, border ? shade(outfit.trim, 0.6) : cloth(outfit, x, y, random));
            for (int down = 0; down < 8; down++) {
                if (down == 7 && y % 2 == 0) continue;
                int color = down >= 6 || border ? shade(outfit.trim, 0.45 + random.nextDouble() * 0.3) : cloth(outfit, down, y, random);
                paint(image, gear, right + down, y, color);
                paint(image, gear, left - 1 - down, y, color);
            }
        }
    }

    private static void paint(BufferedImage image, boolean[][] gear, int x, int y, int color) {
        if (!gear[x][y]) image.setRGB(x, y, color);
    }

    // ---- colours ----

    private static float[] hsb(int color) {
        return Color.RGBtoHSB(color >> 16 & 255, color >> 8 & 255, color & 255, null);
    }

    private static double light(int color) {
        return (color >> 16 & 255) * 0.3 + (color >> 8 & 255) * 0.59 + (color & 255) * 0.11;
    }

    private static int shade(int[] ramp, double at) {
        double place = Math.max(0, Math.min(1, at)) * (ramp.length - 1);
        int low = Math.min(ramp.length - 2, (int) place);
        double part = place - low;
        int color = 0xFF000000;
        for (int shift = 0; shift <= 16; shift += 8) {
            double mixed = (ramp[low] >> shift & 255) * (1 - part) + (ramp[low + 1] >> shift & 255) * part;
            color |= (int) Math.round(mixed) << shift;
        }
        return color;
    }
}
