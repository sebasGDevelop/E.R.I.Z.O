package dev.erizo.firewall.client.assets;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.graphics.g3d.Model;
import com.badlogic.gdx.utils.Disposable;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import net.mgsx.gltf.loaders.glb.GLBLoader;
import net.mgsx.gltf.scene3d.scene.SceneAsset;

/**
 * Resolves asset ids through the manifest, loading real files and falling back to placeholders.
 */
public final class GltfAssetCatalog implements AssetCatalog, Disposable {

    private static final int FONT_SIZE = 19;

    private final AssetManifest manifest;
    private final Function<String, FileHandle> files;
    private final PlaceholderFactory placeholders;
    private final MissingAssetLog missing;
    private final Map<String, SceneAsset> loadedModels = new HashMap<>();
    private final Map<String, Model> placeholderModels = new HashMap<>();
    private final Map<String, TextureRegion> loadedIcons = new HashMap<>();
    private final Map<String, BitmapFont> loadedFonts = new HashMap<>();
    private final Map<String, Sound> loadedSounds = new HashMap<>();
    private final BitmapFont defaultFont = new BitmapFont();
    private TextureRegion placeholderIcon;

    public GltfAssetCatalog(
            AssetManifest manifest,
            Function<String, FileHandle> files,
            PlaceholderFactory placeholders,
            MissingAssetLog missing) {
        this.manifest = manifest;
        this.files = files;
        this.placeholders = placeholders;
        this.missing = missing;
    }

    @Override
    public Model model(String id) {
        Optional<FileHandle> file = existing(AssetKind.MODEL, id);
        if (file.isEmpty()) {
            return placeholderModels.computeIfAbsent(id, placeholders::modelFor);
        }
        // A GLBLoader retains mesh indices and ownership across loads. Each file needs its own loader.
        return loadedModels.computeIfAbsent(id, key -> new GLBLoader().load(file.get())).scene.model;
    }

    @Override
    public Model model(String id, String theme) {
        return model(ThemedModelIds.resolve(id, theme, manifest));
    }

    @Override
    public TextureRegion icon(String id) {
        return existing(AssetKind.ICON, id)
                .map(file -> loadedIcons.computeIfAbsent(id, key -> {
                    Texture texture = new Texture(file, true);
                    texture.setFilter(Texture.TextureFilter.MipMapLinearLinear, Texture.TextureFilter.Linear);
                    return new TextureRegion(texture);
                }))
                .orElseGet(this::placeholderIcon);
    }

    @Override
    public Sound sound(String id) {
        return existing(AssetKind.SOUND, id)
                .map(file -> loadedSounds.computeIfAbsent(id, key -> Gdx.audio.newSound(file)))
                .orElse(null);
    }

    @Override
    public BitmapFont font(String id) {
        return existing(AssetKind.FONT, id)
                .map(file -> loadedFonts.computeIfAbsent(id, key -> generateFont(file, key)))
                .orElse(defaultFont);
    }

    private Optional<FileHandle> existing(AssetKind kind, String id) {
        Optional<String> path = manifest.path(kind, id);
        if (path.isEmpty()) {
            missing.reportMissing(kind, id);
            return Optional.empty();
        }
        FileHandle file = files.apply(path.get());
        if (!file.exists()) {
            missing.reportMissing(kind, id);
            return Optional.empty();
        }
        return Optional.of(file);
    }

    private TextureRegion placeholderIcon() {
        if (placeholderIcon == null) {
            placeholderIcon = new TextureRegion(placeholders.iconTexture());
        }
        return placeholderIcon;
    }

    private BitmapFont generateFont(FileHandle file, String id) {
        boolean heading = id.equals("font.title");
        FreeTypeFontGenerator generator = new FreeTypeFontGenerator(file);
        FreeTypeFontGenerator.FreeTypeFontParameter parameter =
                new FreeTypeFontGenerator.FreeTypeFontParameter();
        parameter.size = switch (id) {
            case "font.title" -> 68;
            case "font.accent" -> 22;
            default -> FONT_SIZE;
        };
        parameter.minFilter = Texture.TextureFilter.Linear;
        parameter.magFilter = Texture.TextureFilter.Linear;
        if (heading) {
            parameter.borderWidth = 3;
            parameter.borderColor = Color.valueOf("392137");
            parameter.shadowOffsetY = 4;
        }
        BitmapFont font = generator.generateFont(parameter);
        generator.dispose();
        return font;
    }

    @Override
    public void dispose() {
        loadedModels.values().forEach(SceneAsset::dispose);
        placeholderModels.values().forEach(Model::dispose);
        loadedIcons.values().forEach(region -> region.getTexture().dispose());
        loadedFonts.values().forEach(BitmapFont::dispose);
        loadedSounds.values().forEach(Sound::dispose);
        if (placeholderIcon != null) {
            placeholderIcon.getTexture().dispose();
        }
        defaultFont.dispose();
    }
}
