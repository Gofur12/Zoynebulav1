package zoyynebula.gui;

import net.minecraft.client.gui.DrawContext;

/**
 * Sidebar icons drawn from tiny pixel bitmaps with plain fills, so they can never fail to load.
 * Each of the 9 pages has its own unique shape.
 */
public final class Icons {
    private Icons() {}

    private static final String[][] BITMAPS = {
            // HOME
            {"....##....", "...####...", "..######..", ".########.", "##########", ".########.", ".###..###.", ".###..###.", ".###..###.", ".###..###."},
            // PERFORMANCE (bolt)
            {"......##..", ".....##...", "....##....", "...##.....", "..#######.", ".#######..", ".....##...", "....##....", "...##.....", "..##......"},
            // GRAPHICS (monitor)
            {"##########", "#........#", "#.######.#", "#.######.#", "#.######.#", "#........#", "##########", "....##....", "...####...", "..######.."},
            // MEMORY (chip)
            {"#.#.#.#.#.", "##########", "#........#", "#.##..##.#", "#.##..##.#", "#........#", "##########", "#.#.#.#.#.", "..........", ".........."},
            // CPU
            {"..#.#.#...", ".########.", "##......##", ".#.####.#.", "##.####.##", ".#.####.#.", "##......##", ".########.", "..#.#.#...", ".........."},
            // PROFILES (person)
            {"...####...", "..######..", "..######..", "...####...", "..........", "..######..", ".########.", "##########", "##########", "##########"},
            // SOUND (speaker + waves)
            {"...#......", "..##...#..", "####....#.", "####..#..#", "####..#..#", "####....#.", "..##...#..", "...#......", "..........", ".........."},
            // APPEARANCE (sparkle)
            {".....##...", ".....##...", "....####..", "##########", ".########.", "..######..", ".########.", "####..####", "##......##", ".........."},
            // ABOUT (info)
            {"..######..", ".########.", "####..####", "####..####", "##########", "###....###", "####..####", "####..####", ".########.", "..######.."},
    };

    public static void draw(DrawContext ctx, int icon, int x, int y, int color) {
        String[] rows = BITMAPS[Math.max(0, Math.min(BITMAPS.length - 1, icon))];
        for (int r = 0; r < rows.length; r++) {
            String row = rows[r];
            int c = 0;
            while (c < row.length()) {
                if (row.charAt(c) == '#') { // merge horizontal runs into one fill
                    int start = c;
                    while (c < row.length() && row.charAt(c) == '#') c++;
                    Draw.fill(ctx, x + start, y + r, x + c, y + r + 1, color);
                } else {
                    c++;
                }
            }
        }
    }
}
