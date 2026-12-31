package dev.hyperion.verification;

import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.Version;
import net.fabricmc.loader.impl.FabricLoaderImpl;
import net.fabricmc.loader.impl.discovery.DirectoryModCandidateFinder;
import net.fabricmc.loader.impl.discovery.ModCandidateImpl;
import net.fabricmc.loader.impl.discovery.ModDiscoverer;
import net.fabricmc.loader.impl.discovery.ModResolutionException;
import net.fabricmc.loader.impl.discovery.ModResolver;
import net.fabricmc.loader.impl.game.GameProvider;
import net.fabricmc.loader.impl.launch.FabricLauncher;
import net.fabricmc.loader.impl.launch.FabricLauncherBase;
import net.fabricmc.loader.impl.metadata.BuiltinModMetadata;
import net.fabricmc.loader.impl.metadata.DependencyOverrides;
import net.fabricmc.loader.impl.metadata.VersionOverrides;

import java.lang.reflect.Proxy;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipInputStream;

/**
 * Run Loader's discovery and solver on the final, installed file. Only the game provider
 * and launcher are simulated. This does not initialize Minecraft or apply mixins.
 */
public final class VerifyPack {
    private static EnvType environment;
    private static final FabricLoaderImpl LOADER = FabricLoaderImpl.INSTANCE;

    public static void main(String[] args) throws Exception {
        Path pack = Path.of(args[0]);
        Path work = Files.createTempDirectory(Path.of(args[1]), "resolution-");
        Path mods = Files.createDirectory(work.resolve("mods"));
        Path loader = Path.of(FabricLoaderImpl.class.getProtectionDomain().getCodeSource().getLocation().toURI());
        Path distribution = Files.copy(pack, mods.resolve(pack.getFileName()));
        Path loaderMod = Files.copy(loader, mods.resolve(loader.getFileName()));
        Path api = mods.resolve("fabric-api.jar");
        try {
            FabricLauncherBase.setLauncher(proxy(FabricLauncher.class, method -> switch (method) {
                case "getEnvironmentType" -> environment;
                case "isDevelopment" -> false;
                default -> throw new UnsupportedOperationException(method);
            }));
            int targets = (args.length - 2) / 3;
            try (var zip = new ZipFile(pack.toFile())) {
                var embedded = zip.stream().filter(e -> e.getName().endsWith(".jar")).toList();
                long declared = java.util.stream.IntStream.range(0, targets).mapToObj(i -> args[3 + i * 3]).distinct().count();
                require(embedded.size() == declared && declared > 0, "Unexpected nested JAR count: " + embedded.size());
                require(zip.getEntry("assets/hyperion/ui/book.ttf") != null, "Missing shared assets");
                require(zip.stream().noneMatch(e -> e.getName().endsWith(".class")), "Wrapper must be code-free");
                String icon = "assets/hyperion/icon.png";
                require(zip.getEntry(icon) != null, "Missing wrapper icon");
                byte[] expectedIcon = zip.getInputStream(zip.getEntry(icon)).readAllBytes();
                for (ZipEntry module : embedded) {
                    boolean hasIcon = false;
                    try (var inner = new ZipInputStream(zip.getInputStream(module))) {
                        for (ZipEntry file; (file = inner.getNextEntry()) != null;) {
                            if (file.getName().equals(icon)) hasIcon = Arrays.equals(expectedIcon, inner.readAllBytes());
                            require(!file.getName().endsWith(".ttf"), "Duplicate fonts in " + module);
                        }
                    }
                    require(hasIcon, "Missing or incorrect module icon in " + module);
                }
            }
            for (int i = 2; i < args.length; i += 3) {
                Files.copy(Path.of(args[i + 2]), api);
                check(mods, args[i], EnvType.CLIENT, "META-INF/jars/" + args[i + 1]);
                Files.delete(api);
            }
            check(mods, args[2], EnvType.SERVER, null);
            check(mods, args[2], EnvType.CLIENT, null);
            System.out.println("Verified " + targets + " Minecraft/API combinations, server exclusion and missing API rejection");
        } finally {
            Files.deleteIfExists(api);
            Files.deleteIfExists(distribution);
            Files.deleteIfExists(loaderMod);
            Files.delete(mods);
            Files.delete(work);
        }
    }

    private static void check(Path mods, String gameVersion, EnvType side, String expected) throws Exception {
        environment = side;
        var game = new GameProvider.BuiltinMod(List.of(mods.getParent()),
                new BuiltinModMetadata.Builder("minecraft", gameVersion).build());
        LOADER.setGameProvider(proxy(GameProvider.class, method -> switch (method) {
            case "getBuiltinMods" -> List.of(game);
            case "getLaunchDirectory" -> mods.getParent();
            default -> throw new UnsupportedOperationException(method);
        }));
        var finder = new ModDiscoverer(new VersionOverrides(), new DependencyOverrides(mods.getParent()));
        finder.addCandidateFinder(new DirectoryModCandidateFinder(mods, false));
        Map<String, Set<ModCandidateImpl>> disabled = new HashMap<>();
        var candidates = finder.discoverMods(LOADER, disabled);
        if (expected != null) {
            var version = Version.parse(gameVersion);
            var matching = candidates.stream().filter(m -> m.getId().equals("hyperion"))
                    .filter(m -> m.getDependencies().stream().anyMatch(d ->
                            d.getModId().equals("minecraft") && d.matches(version)))
                    .map(ModCandidateImpl::getLocalPath).toList();
            require(matching.equals(List.of(expected)), gameVersion + " candidates: " + matching);
            var wrapper = candidates.stream().filter(m -> m.getId().equals("hyperion-wrapper")).findFirst().orElseThrow();
            require(wrapper.getDependencies().stream().anyMatch(d ->
                    d.getModId().equals("hyperion") && d.matches(wrapper.getVersion())), "Wrapper must require the implementation");
        }
        try {
            var resolved = ModResolver.resolve(candidates, side, disabled);
            boolean wrapper = resolved.stream().anyMatch(m -> m.getId().equals("hyperion-wrapper"));
            var selected = resolved.stream().filter(m -> m.getId().equals("hyperion")).toList();
            if (side == EnvType.SERVER) {
                require(!wrapper && selected.isEmpty(), "Client mod was selected on server");
            } else {
                require(expected != null, "Loader accepted the distribution without Fabric API");
                require(wrapper && selected.size() == 1 && expected.equals(selected.getFirst().getLocalPath()),
                        gameVersion + " selected " + selected);
                System.out.println(gameVersion + " -> " + expected);
            }
        } catch (ModResolutionException e) {
            if (side != EnvType.CLIENT || expected != null) throw e;
        }
    }

    private static <T> T proxy(Class<T> type, java.util.function.Function<String, Object> handler) {
        return type.cast(Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type},
                (obj, method, args) -> handler.apply(method.getName())));
    }

    private static void require(boolean ok, String message) {
        if (!ok) throw new IllegalStateException(message);
    }
}
