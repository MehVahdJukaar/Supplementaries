package net.mehvahdjukaar.supplementaries.client;

public class LeatherPatternTexturesRegistry {

    /*
    private static final Map<String, Identifier> MAP = new HashMap<>() {{
        Arrays.stream(BannerPattern.values()).filter(b -> b.hasPatternItem).forEach(p -> {
            String name = p.getFilename();
            put(name, Supplementaries.res("textures/entity/leather_patterns/" + name.replace(":", "/") + ".png"));
        });
    }};



    public static Identifier getTexture(String patternName) {
        return MAP.get(patternName);
    }

    public static Identifier getTexture(BannerPattern pattern) {
        return getTexture(pattern.getFilename());
    }

    @Nullable
    public static Identifier getTexture(ItemStack stack) {
        CompoundTag compoundtag = stack.getTagElement("display");
        if (compoundtag != null) {
            return getTexture(compoundtag.getString("pattern"));
        }
        return null;//getTexture(BannerPattern.SKULL);
    }
    */


}
