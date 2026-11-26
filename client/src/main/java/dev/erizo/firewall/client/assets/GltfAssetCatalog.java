package dev.erizo.firewall.client.assets;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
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

    private final AssetManifest manifest;
    private final Function<String, FileHandle> files;
    private final PlaceholderFactory placeholders;
    private final MissingAssetLog missing;
    private final GLBLoader glbLoader = new GLBLoader();
    private final Map<String, SceneAsset> loadedModels = new HashMap<>();
    private final Map<String, Model> placeholderModels = new HashMap<>();
    private final BitmapFont defaultFont = new BitmapFont();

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
        return loadedModels.computeIfAbsent(id, key -> glbLoader.load(file.get())).scene.model;
    }

    @Override
    public TextureRegion icon(String id) {
        return existing(AssetKind.ICON, id)
                .map(file -> new TextureRegion(new Texture(file)))
                .orElse(null);
    }

    @Override
    public Sound sound(String id) {
        return existing(AssetKind.SOUND, id)
                .map(Gdx.audio::newSound)
                .orElse(null);
    }

    @Override
    public BitmapFont font(String id) {
        return defaultFont;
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

    @Override
    public void dispose() {
        loadedModels.values().forEach(SceneAsset::dispose);
        placeholderModels.values().forEach(Model::dispose);
        defaultFont.dispose();
    }
}
