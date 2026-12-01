package net.ltxprogrammer.changed.data;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import net.minecraft.Util;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackSelectionConfig;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PathPackResources;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.Pack.Position;
import net.minecraft.server.packs.repository.Pack.ResourcesSupplier;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.repository.RepositorySource;
import net.neoforged.fml.loading.FMLLoader;

public class BuiltinRepositorySource implements RepositorySource {
    private final String modId;
    private final Path modFile;
    private final boolean isJar;
    private final Set<String> packIds = new HashSet<>();
    private final PackType packType;
    private final String packsFolder;
    private static final EnumMap<PackType, String> NAMED_FOLDERS = Util.make(new EnumMap<>(PackType.class), map -> {
        map.put(PackType.CLIENT_RESOURCES, "resourcepacks");
        map.put(PackType.SERVER_DATA, "datapacks");
    });
    private static final String MCMETA = "pack.mcmeta";

    public BuiltinRepositorySource(PackType type, String modId) throws IOException, NullPointerException {
        this.modId = modId;
        this.modFile = FMLLoader.getLoadingModList().getModFileById(modId).getFile().getFilePath();
        this.packType = type;
        this.packsFolder = NAMED_FOLDERS.getOrDefault(type, type.getDirectory());
        File file = this.modFile.toFile();
        if (file.isDirectory()) {
            this.isJar = false;
            Path packsDir = this.modFile.resolve(this.packsFolder);
            if (Files.isDirectory(packsDir)) {
                try (var stream = Files.walk(packsDir, 1)) {
                    stream.filter(path -> path.resolve(MCMETA).toFile().isFile())
                        .forEach(path -> this.packIds.add(path.getFileName().toString()));
                }
            }
        } else {
            if (!file.isFile()) {
                throw new IOException("Invalid mod format");
            }

            this.isJar = true;
            try (ZipFile jar = new ZipFile(this.modFile.toFile())) {
                jar.stream()
                    .filter(ZipEntry::isDirectory)
                    .filter(entry -> entry.getName().startsWith(this.packsFolder + "/") && jar.getEntry(entry.getName() + MCMETA) != null)
                    .forEach(entry -> this.packIds.add(new File(entry.getName()).getName()));
            }
        }
    }

    @Override
    public void loadPacks(Consumer<Pack> out) {
        for (String id : this.packIds) {
            String fullId = this.modId + ":" + id;
            PackLocationInfo info = new PackLocationInfo(
                fullId,
                Component.translatable("builtin_resources." + fullId),
                PackSource.BUILT_IN,
                Optional.empty()
            );
            PackSelectionConfig selection = new PackSelectionConfig(false, Position.TOP, false);
            Pack pack = Pack.readMetaAndCreate(
                info,
                this.createSupplier(this.modFile.toFile(), id),
                this.packType,
                selection
            );
            if (pack instanceof PackExtender ext) {
                ext.setIncludeByDefault(false);
            }

            if (pack != null) {
                out.accept(pack);
            }
        }
    }

    private ResourcesSupplier createSupplier(File file, String packName) {
        if (this.isJar) {
            String prefix = this.packsFolder + "/" + packName + "/";
            return new ResourcesSupplier() {
                @Override
                public PackResources openPrimary(PackLocationInfo location) {
                    return new JarredPackResources(location, file, prefix);
                }

                @Override
                public PackResources openFull(PackLocationInfo location, Pack.Metadata metadata) {
                    return new JarredPackResources(location, file, prefix);
                }
            };
        } else {
            return new PathPackResources.PathResourcesSupplier(Path.of(file.getPath(), this.packsFolder, packName));
        }
    }
}
