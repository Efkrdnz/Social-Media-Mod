package io.github.efkrdnz.blockphone.client.browser;

import java.util.Locale;

/**
 * Sites a video from the gallery can be posted to through the Browser. Each opens on the
 * computer version of the site, as only that takes video uploads, at the page to post from.
 */
public enum ShareTarget {
    INSTAGRAM("Instagram", "Insta", "https://www.instagram.com/", 0xFFC0407A),
    TIKTOK("TikTok", "TikTok", "https://www.tiktok.com/tiktokstudio/upload", 0xFF202028);

    private final String label;
    private final String shortLabel;
    private final String url;
    private final int color;

    ShareTarget(String label, String shortLabel, String url, int color) {
        this.label = label;
        this.shortLabel = shortLabel;
        this.url = url;
        this.color = color;
    }

    public String label() {
        return label;
    }

    /** For buttons on the phone's small screen. */
    public String shortLabel() {
        return shortLabel;
    }

    public String url() {
        return url;
    }

    public int color() {
        return color;
    }

    /** The key of the hint shown over the page until the video is handed over. */
    public String hintKey() {
        return "browser.blockphone.share_hint." + name().toLowerCase(Locale.ROOT);
    }
}
