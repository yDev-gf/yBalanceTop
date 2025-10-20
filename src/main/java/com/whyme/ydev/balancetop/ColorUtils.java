 package com.whyme.ydev.balancetop;

 import net.kyori.adventure.text.Component;
 import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
 import net.kyori.adventure.text.minimessage.MiniMessage;

 public class ColorUtils {

     private static final LegacyComponentSerializer LEGACY_SERIALIZER = LegacyComponentSerializer.legacySection();
     private static final MiniMessage MINI_MESSAGE = MiniMessage.miniMessage();

     public static String processColors(String text) {
         if (text == null || text.isEmpty()) {
             return text;
         }

         if (containsMiniMessage(text)) {
             Component miniMessageComponent = MINI_MESSAGE.deserializeOrNull(text);
             if (miniMessageComponent != null) {
                 return LEGACY_SERIALIZER.serialize(miniMessageComponent);
             }
         }

         text = processHexColors(text);

         text = text.replace("&", "§");

         return text;
     }

     public static String processHexColors(String text) {
        java.util.regex.Pattern hexPattern = java.util.regex.Pattern.compile("#([0-9A-Fa-f]{6}|[0-9A-Fa-f]{3})");
        java.util.regex.Matcher matcher = hexPattern.matcher(text);

        StringBuffer sb = new StringBuffer();
        while (matcher.find()) {
            String hex = matcher.group(1);
            String replacement = convertHexToMinecraft(hex);
            matcher.appendReplacement(sb, replacement);
        }
        matcher.appendTail(sb);

        return sb.toString();
    }

    private static String convertHexToMinecraft(String hex) {
        if (hex.length() == 3) {
            hex = String.valueOf(hex.charAt(0)) + hex.charAt(0) +
                  String.valueOf(hex.charAt(1)) + hex.charAt(1) +
                  String.valueOf(hex.charAt(2)) + hex.charAt(2);
        }

        StringBuilder minecraftColor = new StringBuilder("§x");
        for (char c : hex.toCharArray()) {
            minecraftColor.append("§").append(c);
        }

         return minecraftColor.toString();
     }

     public static boolean containsMiniMessage(String text) {
         return text != null && (text.contains("<") && text.contains(">"));
     }

     public static boolean containsHexColors(String text) {
         return text != null && text.contains("#") &&
                java.util.regex.Pattern.compile("#([0-9A-Fa-f]{6}|[0-9A-Fa-f]{3})").matcher(text).find();
     }

     public static String processMiniMessage(String text) {
         if (text == null || text.isEmpty()) {
             return text;
         }

         if (containsMiniMessage(text)) {
             Component miniMessageComponent = MINI_MESSAGE.deserializeOrNull(text);
             if (miniMessageComponent != null) {
                 return LEGACY_SERIALIZER.serialize(miniMessageComponent);
             }
         }

         return text;
     }

     public static String processLegacyColors(String text) {
         if (text == null || text.isEmpty()) {
             return text;
         }

         text = processHexColors(text);

         text = text.replace("&", "§");

         return text;
     }
 }
