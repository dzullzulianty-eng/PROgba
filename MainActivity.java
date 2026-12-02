package com.gbapocketpro;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.provider.DocumentsContract;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import com.gbapocketpro.engine.EmulatorSDLActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Locale;

public final class MainActivity extends Activity {
    private static final int REQ_PICK_ROM = 4101;
    private static final int REQ_PICK_FOLDER = 4102;
    private static final String PREFS = "gba_pocket_pro";
    private static final String KEY_ROMS = "rom_library_v1";
    private static final int BG = Color.rgb(8, 13, 24);
    private static final int PANEL = Color.rgb(17, 27, 45);
    private static final int PANEL_2 = Color.rgb(22, 37, 59);
    private static final int CYAN = Color.rgb(82, 215, 232);
    private static final int TEXT = Color.rgb(239, 246, 255);
    private static final int MUTED = Color.rgb(151, 170, 194);

    private LinearLayout page;
    private LinearLayout gameList;
    private EditText search;
    private TextView countLabel;
    private final ArrayList<GameItem> games = new ArrayList<>();
    private String activeTab = "HOME";

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_NOTHING);
        loadGames();
        buildHome();
    }

    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private GradientDrawable rounded(int color, int radiusDp, int strokeColor, int strokeDp) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radiusDp));
        if (strokeDp > 0) d.setStroke(dp(strokeDp), strokeColor);
        return d;
    }

    private GradientDrawable gradient(int start, int end, int radiusDp) {
        GradientDrawable d = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[] { start, end });
        d.setCornerRadius(dp(radiusDp));
        return d;
    }

    private TextView text(String value, int sizeSp, int color, boolean bold) {
        TextView v = new TextView(this);
        v.setText(value);
        v.setTextSize(sizeSp);
        v.setTextColor(color);
        if (bold) v.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        return v;
    }

    private LinearLayout vertical() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    private LinearLayout horizontal() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.HORIZONTAL);
        l.setGravity(Gravity.CENTER_VERTICAL);
        return l;
    }

    private LinearLayout.LayoutParams lp(int width, int height) {
        return new LinearLayout.LayoutParams(width < 0 ? width : dp(width), height < 0 ? height : dp(height));
    }

    private void buildHome() {
        page = vertical();
        page.setBackgroundColor(BG);

        LinearLayout header = horizontal();
        header.setPadding(dp(20), dp(18), dp(20), dp(12));
        TextView mark = text("G", 24, BG, true);
        mark.setGravity(Gravity.CENTER);
        mark.setBackground(gradient(CYAN, Color.rgb(90, 155, 255), 14));
        header.addView(mark, lp(46, 46));

        LinearLayout brand = vertical();
        brand.setPadding(dp(12), 0, 0, 0);
        brand.addView(text("GBA POCKET PRO", 16, TEXT, true));
        TextView sub = text("RETRO GAME STATION", 9, MUTED, true);
        sub.setLetterSpacing(0.15f);
        brand.addView(sub);
        header.addView(brand, new LinearLayout.LayoutParams(0, -2, 1));

        TextView core = text("●  mGBA CORE", 10, CYAN, true);
        core.setPadding(dp(11), dp(8), dp(11), dp(8));
        core.setBackground(rounded(Color.rgb(17, 48, 60), 18, Color.rgb(35, 93, 111), 1));
        header.addView(core);
        page.addView(header);

        LinearLayout nav = horizontal();
        nav.setPadding(dp(16), dp(4), dp(16), dp(14));
        nav.addView(navButton("HOME", true), new LinearLayout.LayoutParams(0, dp(38), 1));
        nav.addView(navButton("LIBRARY", false), new LinearLayout.LayoutParams(0, dp(38), 1));
        nav.addView(navButton("SETTINGS", false), new LinearLayout.LayoutParams(0, dp(38), 1));
        page.addView(nav);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(false);
        LinearLayout content = vertical();
        content.setPadding(dp(18), dp(3), dp(18), dp(28));

        LinearLayout hero = vertical();
        hero.setPadding(dp(20), dp(20), dp(20), dp(20));
        hero.setBackground(gradient(Color.rgb(23, 62, 91), Color.rgb(22, 31, 62), 22));
        TextView eyebrow = text("YOUR CLASSIC LIBRARY", 10, CYAN, true);
        eyebrow.setLetterSpacing(0.15f);
        hero.addView(eyebrow);
        TextView title = text("Play the classics.\nKeep the memories.", 25, TEXT, true);
        LinearLayout.LayoutParams titleLp = lp(-1, -2);
        titleLp.topMargin = dp(10);
        hero.addView(title, titleLp);
        TextView description = text("A clean, lightweight Game Boy Advance player powered by the mGBA engine.", 12, Color.rgb(201, 217, 237), false);
        description.setLineSpacing(dp(3), 1f);
        LinearLayout.LayoutParams descLp = lp(-1, -2);
        descLp.topMargin = dp(8);
        hero.addView(description, descLp);
        LinearLayout actions = horizontal();
        LinearLayout.LayoutParams actionsLp = lp(-1, 48);
        actionsLp.topMargin = dp(18);
        hero.addView(actions, actionsLp);
        Button add = button("＋  ADD ROM", true);
        actions.addView(add, new LinearLayout.LayoutParams(0, -1, 1));
        add.setOnClickListener(v -> pickRom());
        View actionGap = new View(this);
        actions.addView(actionGap, lp(9, 1));
        Button scan = button("SCAN FOLDER", false);
        actions.addView(scan, new LinearLayout.LayoutParams(0, -1, 1));
        scan.setOnClickListener(v -> pickFolder());
        content.addView(hero);

        LinearLayout stats = horizontal();
        stats.setPadding(0, dp(14), 0, dp(18));
        stats.addView(statCard("GAMES", String.valueOf(games.size())), new LinearLayout.LayoutParams(0, dp(72), 1));
        View spacer = new View(this);
        stats.addView(spacer, lp(10, 1));
        stats.addView(statCard("PLATFORM", "GBA / GB / GBC"), new LinearLayout.LayoutParams(0, dp(72), 1));
        content.addView(stats);

        LinearLayout heading = horizontal();
        heading.addView(text("YOUR LIBRARY", 13, TEXT, true), new LinearLayout.LayoutParams(0, -2, 1));
        countLabel = text(games.size() + " GAMES", 10, CYAN, true);
        heading.addView(countLabel);
        content.addView(heading);

        search = new EditText(this);
        search.setSingleLine(true);
        search.setTextColor(TEXT);
        search.setHintTextColor(MUTED);
        search.setHint("Search your games...");
        search.setTextSize(13);
        search.setPadding(dp(14), 0, dp(14), 0);
        search.setBackground(rounded(PANEL, 14, Color.rgb(37, 57, 82), 1));
        LinearLayout.LayoutParams searchLp = lp(-1, 46);
        searchLp.topMargin = dp(12);
        searchLp.bottomMargin = dp(12);
        content.addView(search, searchLp);

        gameList = vertical();
        content.addView(gameList);
        TextView hint = text("TIP  •  Import ROM files you own. The original file is copied into the app's private library so gameplay can access it safely.", 10, MUTED, false);
        hint.setLineSpacing(dp(3), 1f);
        LinearLayout.LayoutParams hintLp = lp(-1, -2);
        hintLp.topMargin = dp(18);
        content.addView(hint, hintLp);

        scroll.addView(content);
        page.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        TextView footer = text("GBA POCKET PRO     •     BUILT FOR ANDROID", 9, Color.rgb(101, 123, 150), true);
        footer.setGravity(Gravity.CENTER);
        footer.setPadding(0, dp(10), 0, dp(13));
        page.addView(footer);

        setContentView(page);
        search.addTextChangedListener(new android.text.TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { renderGames(); }
            @Override public void afterTextChanged(android.text.Editable s) { }
        });
        renderGames();
    }

    private View navButton(String label, boolean selected) {
        TextView v = text(label, 10, selected ? CYAN : MUTED, true);
        v.setGravity(Gravity.CENTER);
        v.setBackground(rounded(selected ? Color.rgb(17, 48, 62) : Color.TRANSPARENT, 12,
                selected ? Color.rgb(39, 102, 119) : Color.TRANSPARENT, selected ? 1 : 0));
        v.setOnClickListener(view -> {
            if ("SETTINGS".equals(label)) showSettings();
            else if ("LIBRARY".equals(label)) {
                if (search != null) {
                    search.requestFocus();
                    ((android.view.inputmethod.InputMethodManager) getSystemService(INPUT_METHOD_SERVICE))
                            .showSoftInput(search, android.view.inputmethod.InputMethodManager.SHOW_IMPLICIT);
                }
            }
        });
        return v;
    }

    private View statCard(String label, String value) {
        LinearLayout card = vertical();
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(13), dp(10), dp(13), dp(10));
        card.setBackground(rounded(PANEL, 15, Color.rgb(31, 49, 73), 1));
        card.addView(text(label, 9, MUTED, true));
        TextView val = text(value, value.length() > 11 ? 12 : 19, TEXT, true);
        LinearLayout.LayoutParams p = lp(-1, -2);
        p.topMargin = dp(4);
        card.addView(val, p);
        return card;
    }

    private Button button(String label, boolean primary) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextSize(11);
        b.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        b.setAllCaps(false);
        b.setTextColor(primary ? BG : TEXT);
        b.setBackground(primary ? gradient(CYAN, Color.rgb(109, 174, 255), 14)
                : rounded(PANEL_2, 13, Color.rgb(43, 69, 98), 1));
        b.setPadding(dp(12), 0, dp(12), 0);
        return b;
    }

    private void pickRom() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("*/*");
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
        startActivityForResult(intent, REQ_PICK_ROM);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode != RESULT_OK || data == null || data.getData() == null) return;
        if (requestCode == REQ_PICK_FOLDER) {
            scanSelectedFolder(data.getData(), data.getFlags());
            return;
        }
        if (requestCode != REQ_PICK_ROM) return;
        Uri uri = data.getData();
        String name = queryDisplayName(uri);
        if (!isSupported(name)) {
            toast("Unsupported file. Choose GBA, GB, GBC or ZIP ROM.");
            return;
        }
        try {
            int flags = data.getFlags() & Intent.FLAG_GRANT_READ_URI_PERMISSION;
            if (flags != 0) getContentResolver().takePersistableUriPermission(uri, flags);
        } catch (Exception ignored) { }
        try {
            if (containsUri(uri.toString())) {
                toast("This ROM is already in your library.");
                return;
            }
            File local = copyRomToPrivateStorage(uri, name);
            addGame(uri.toString(), name, local.getAbsolutePath());
            loadGames();
            buildHome();
            toast("Added to your library: " + name);
        } catch (Exception e) {
            toast("Could not import ROM: " + e.getMessage());
        }
    }


    private void pickFolder() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
        startActivityForResult(intent, REQ_PICK_FOLDER);
    }

    private void scanSelectedFolder(Uri treeUri, int resultFlags) {
        try {
            int flags = resultFlags & (Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
            if ((flags & Intent.FLAG_GRANT_READ_URI_PERMISSION) != 0) {
                getContentResolver().takePersistableUriPermission(treeUri, flags);
            }
        } catch (Exception ignored) { }
        toast("Scanning folder for supported ROM files…");
        new Thread(() -> {
            int[] count = new int[] { 0 };
            try {
                String rootId = DocumentsContract.getTreeDocumentId(treeUri);
                scanDocumentsTree(treeUri, rootId, 0, new java.util.HashSet<>(), count);
            } catch (Exception e) {
                runOnUiThread(() -> toast("Folder scan failed: " + e.getMessage()));
                return;
            }
            runOnUiThread(() -> {
                loadGames();
                buildHome();
                toast("Folder scan complete. Added " + count[0] + " ROM(s).");
            });
        }, "gba-rom-scan").start();
    }

    private void scanDocumentsTree(Uri treeUri, String documentId, int depth,
                                   java.util.Set<String> visited, int[] added) throws Exception {
        if (depth > 8 || !visited.add(documentId)) return;
        Uri childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, documentId);
        String[] columns = new String[] {
                DocumentsContract.Document.COLUMN_DOCUMENT_ID,
                DocumentsContract.Document.COLUMN_DISPLAY_NAME,
                DocumentsContract.Document.COLUMN_MIME_TYPE
        };
        try (Cursor cursor = getContentResolver().query(childrenUri, columns, null, null, null)) {
            if (cursor == null) return;
            int idCol = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DOCUMENT_ID);
            int nameCol = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DISPLAY_NAME);
            int mimeCol = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_MIME_TYPE);
            while (cursor.moveToNext()) {
                String childId = cursor.getString(idCol);
                String name = cursor.getString(nameCol);
                String mime = cursor.getString(mimeCol);
                if (DocumentsContract.Document.MIME_TYPE_DIR.equals(mime)) {
                    scanDocumentsTree(treeUri, childId, depth + 1, visited, added);
                } else if (name != null && isSupported(name)) {
                    Uri childUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, childId);
                    if (!containsUri(childUri.toString())) {
                        try {
                            File local = copyRomToPrivateStorage(childUri, name);
                            addGame(childUri.toString(), name, local.getAbsolutePath());
                            added[0]++;
                        } catch (Exception ignored) {
                            // Continue scanning other ROM files when one provider item fails.
                        }
                    }
                }
            }
        }
    }

    private boolean containsUri(String uri) {
        JSONArray array = readArray();
        for (int i = 0; i < array.length(); i++) {
            JSONObject o = array.optJSONObject(i);
            if (o != null && uri.equals(o.optString("uri"))) return true;
        }
        return false;
    }

    private String queryDisplayName(Uri uri) {
        String name = "game.gba";
        Cursor cursor = null;
        try {
            cursor = getContentResolver().query(uri, new String[] { OpenableColumns.DISPLAY_NAME }, null, null, null);
            if (cursor != null && cursor.moveToFirst()) {
                int index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if (index >= 0) name = cursor.getString(index);
            }
        } catch (Exception ignored) {
        } finally {
            if (cursor != null) cursor.close();
        }
        return name == null ? "game.gba" : name;
    }

    private boolean isSupported(String name) {
        String n = name.toLowerCase(Locale.ROOT);
        return n.endsWith(".gba") || n.endsWith(".agb") || n.endsWith(".gb") ||
                n.endsWith(".gbc") || n.endsWith(".sgb") || n.endsWith(".cgb") || n.endsWith(".zip");
    }

    private File copyRomToPrivateStorage(Uri uri, String name) throws Exception {
        File dir = new File(getFilesDir(), "roms");
        if (!dir.exists() && !dir.mkdirs()) throw new IllegalStateException("Cannot create ROM folder");
        String safe = name.replaceAll("[^A-Za-z0-9._ -]", "_");
        File target = new File(dir, safe);
        if (target.exists()) target = new File(dir, System.currentTimeMillis() + "_" + safe);
        try (InputStream in = getContentResolver().openInputStream(uri);
             FileOutputStream out = new FileOutputStream(target)) {
            if (in == null) throw new IllegalStateException("Provider returned an empty stream");
            byte[] buffer = new byte[64 * 1024];
            int read;
            while ((read = in.read(buffer)) != -1) out.write(buffer, 0, read);
            out.getFD().sync();
        }
        if (target.length() == 0) {
            target.delete();
            throw new IllegalStateException("The selected file is empty");
        }
        return target;
    }

    private void addGame(String uri, String name, String path) throws Exception {
        JSONArray array = readArray();
        for (int i = 0; i < array.length(); i++) {
            JSONObject old = array.getJSONObject(i);
            if (uri.equals(old.optString("uri"))) return;
        }
        JSONObject item = new JSONObject();
        item.put("uri", uri);
        item.put("name", name);
        item.put("path", path);
        item.put("lastPlayed", 0L);
        array.put(item);
        prefs().edit().putString(KEY_ROMS, array.toString()).apply();
    }

    private JSONArray readArray() {
        try { return new JSONArray(prefs().getString(KEY_ROMS, "[]")); }
        catch (Exception e) { return new JSONArray(); }
    }

    private SharedPreferences prefs() {
        return getSharedPreferences(PREFS, MODE_PRIVATE);
    }

    private void loadGames() {
        games.clear();
        JSONArray array = readArray();
        for (int i = 0; i < array.length(); i++) {
            JSONObject o = array.optJSONObject(i);
            if (o == null) continue;
            String path = o.optString("path", "");
            if (path.isEmpty() || !new File(path).exists()) continue;
            games.add(new GameItem(o.optString("uri"), o.optString("name", "Unknown Game"), path,
                    o.optLong("lastPlayed", 0L)));
        }
    }

    private void renderGames() {
        if (gameList == null) return;
        gameList.removeAllViews();
        if (countLabel != null) countLabel.setText(games.size() + " GAMES");
        String query = search == null ? "" : search.getText().toString().trim().toLowerCase(Locale.ROOT);
        int shown = 0;
        for (GameItem game : games) {
            if (!game.name.toLowerCase(Locale.ROOT).contains(query)) continue;
            gameList.addView(gameCard(game));
            shown++;
        }
        if (shown == 0) {
            LinearLayout empty = vertical();
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(dp(18), dp(24), dp(18), dp(24));
            empty.setBackground(rounded(PANEL, 16, Color.rgb(31, 49, 73), 1));
            empty.addView(text(games.isEmpty() ? "Your library is waiting" : "No matching games", 15, TEXT, true));
            TextView msg = text(games.isEmpty() ? "Tap ADD ROM to import a file, or SCAN FOLDER to find ROMs in a folder you choose." : "Try another title or filename.", 11, MUTED, false);
            msg.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams mp = lp(-1, -2); mp.topMargin = dp(7); empty.addView(msg, mp);
            gameList.addView(empty);
        }
    }

    private View gameCard(GameItem game) {
        LinearLayout card = horizontal();
        card.setPadding(dp(12), dp(11), dp(12), dp(11));
        card.setBackground(rounded(PANEL, 16, Color.rgb(32, 50, 74), 1));
        LinearLayout.LayoutParams cp = lp(-1, -2);
        cp.bottomMargin = dp(9);
        card.setLayoutParams(cp);

        TextView cover = text(initials(game.name), 17, TEXT, true);
        cover.setGravity(Gravity.CENTER);
        cover.setBackground(gradient(Color.rgb(36, 116, 143), Color.rgb(68, 76, 153), 13));
        card.addView(cover, lp(54, 62));

        LinearLayout info = vertical();
        info.setPadding(dp(12), 0, dp(8), 0);
        info.addView(text(game.name, 12, TEXT, true));
        TextView ext = text(extension(game.name) + "  •  Imported ROM", 9, MUTED, false);
        LinearLayout.LayoutParams ep = lp(-1, -2); ep.topMargin = dp(6); info.addView(ext, ep);
        card.addView(info, new LinearLayout.LayoutParams(0, -2, 1));

        Button play = button("PLAY", true);
        card.addView(play, lp(74, 40));
        play.setOnClickListener(v -> launchGame(game));
        card.setOnLongClickListener(v -> {
            new AlertDialog.Builder(this).setTitle("Remove game?")
                    .setMessage("Remove " + game.name + " from the library? The imported copy will also be removed.")
                    .setNegativeButton("Cancel", null)
                    .setPositiveButton("Remove", (dialog, which) -> removeGame(game)).show();
            return true;
        });
        return card;
    }

    private void launchGame(GameItem game) {
        File file = new File(game.path);
        if (!file.isFile() || !file.canRead()) {
            toast("ROM file is missing or cannot be read.");
            return;
        }
        updateLastPlayed(game.path);
        Intent intent = new Intent(this, EmulatorSDLActivity.class);
        intent.putExtra(EmulatorSDLActivity.EXTRA_ROM_PATH, file.getAbsolutePath());
        try {
            startActivity(intent);
        } catch (Exception e) {
            toast("Could not launch emulator: " + e.getMessage());
        }
    }

    private void updateLastPlayed(String path) {
        JSONArray array = readArray();
        for (int i = 0; i < array.length(); i++) {
            JSONObject o = array.optJSONObject(i);
            if (o != null && path.equals(o.optString("path"))) {
                o.remove("lastPlayed");
                try { o.put("lastPlayed", System.currentTimeMillis()); } catch (Exception ignored) { }
            }
        }
        prefs().edit().putString(KEY_ROMS, array.toString()).apply();
    }

    private void removeGame(GameItem game) {
        JSONArray old = readArray();
        JSONArray next = new JSONArray();
        for (int i = 0; i < old.length(); i++) {
            JSONObject o = old.optJSONObject(i);
            if (o == null || !game.path.equals(o.optString("path"))) next.put(o);
        }
        prefs().edit().putString(KEY_ROMS, next.toString()).apply();
        try { new File(game.path).delete(); } catch (Exception ignored) { }
        loadGames();
        renderGames();
        toast("Removed from library.");
    }

    private void showSettings() {
        LinearLayout panel = vertical();
        panel.setPadding(dp(20), dp(12), dp(20), dp(12));
        panel.setBackgroundColor(BG);
        panel.addView(text("VIDEO & GAMEPLAY", 11, CYAN, true));
        panel.addView(text("The native mGBA renderer keeps the original 240 × 160 game image and scales it to your phone display.", 13, TEXT, false));
        TextView note = text("Recommended for pixel art: Integer / Nearest scaling. The in-game top-right overlay button hides or shows the touch controls.", 11, MUTED, false);
        LinearLayout.LayoutParams np = lp(-1, -2); np.topMargin = dp(12); panel.addView(note, np);
        panel.addView(text("\nENGINE", 11, CYAN, true));
        panel.addView(text("mGBA 0.11 Android port • ARM64 • SDL2", 12, TEXT, false));
        panel.addView(text("\nROM IMPORT", 11, CYAN, true));
        panel.addView(text("Imported ROM copies are stored in the app-private files/roms folder. Long-press a library item to remove it.", 12, MUTED, false));
        new AlertDialog.Builder(this).setTitle("GBA Pocket Pro Settings")
                .setView(panel).setPositiveButton("Done", null).show();
    }

    private String initials(String name) {
        String base = name;
        int dot = base.lastIndexOf('.');
        if (dot > 0) base = base.substring(0, dot);
        String[] parts = base.trim().split("\\s+");
        if (parts.length == 0 || parts[0].isEmpty()) return "GBA";
        if (parts.length == 1) return parts[0].substring(0, Math.min(3, parts[0].length())).toUpperCase(Locale.ROOT);
        return (parts[0].substring(0, 1) + parts[1].substring(0, 1)).toUpperCase(Locale.ROOT);
    }

    private String extension(String name) {
        int dot = name.lastIndexOf('.');
        return dot >= 0 ? name.substring(dot + 1).toUpperCase(Locale.ROOT) : "ROM";
    }

    private void toast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }

    private static final class GameItem {
        final String uri;
        final String name;
        final String path;
        final long lastPlayed;
        GameItem(String uri, String name, String path, long lastPlayed) {
            this.uri = uri; this.name = name; this.path = path; this.lastPlayed = lastPlayed;
        }
    }
}
