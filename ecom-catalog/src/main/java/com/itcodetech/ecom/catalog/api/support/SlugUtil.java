package com.itcodetech.ecom.catalog.api.support;


public class SlugUtil {
    public static String slugify(String s) {
        if (s == null) return "";
        String n = java.text.Normalizer.normalize(s, java.text.Normalizer.Form.NFD)
                .replaceAll("\\p{InCombiningDiacriticalMarks}+", "");
        n = n.toLowerCase().replaceAll("[^a-z0-9]+","-").replaceAll("(^-|-$)","");
        return n.isBlank() ? "item" : n;
    }
}

