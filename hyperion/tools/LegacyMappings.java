import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.zip.ZipFile;
import net.fabricmc.mappingio.*;
import net.fabricmc.mappingio.adapter.*;
import net.fabricmc.mappingio.format.MappingFormat;
import net.fabricmc.mappingio.tree.MemoryMappingTree;
import net.fabricmc.tinyremapper.*;
import net.fabricmc.tinyremapper.extension.mixin.MixinExtension;

/** Join Mojang's client names and Fabric's intermediary names by their obfuscated source. */
public final class LegacyMappings {
    private static void join(Path mojang,Path intermediary,Path output) throws IOException {
        var tree=new MemoryMappingTree();
        try(var jar=new ZipFile(intermediary.toFile());
            var reader=new InputStreamReader(jar.getInputStream(jar.getEntry("mappings/mappings.tiny")),StandardCharsets.UTF_8)){
            MappingReader.read(reader,tree);
        }
        var names=new MappingNsRenamer(new MappingSourceNsSwitch(tree,"official"),Map.of("source","named","target","official"));
        MappingReader.read(mojang,MappingFormat.PROGUARD_FILE,names);
        if(!tree.getSrcNamespace().equals("official")||!tree.getDstNamespaces().containsAll(List.of("named","intermediary")))
            throw new IOException("Incomplete legacy Minecraft namespaces");
        try(var out=MappingWriter.create(output,MappingFormat.TINY_2_FILE)){tree.accept(out);}
    }
    public static void main(String[] args) throws Exception {
        if(args[0].equals("join")){
            join(Path.of(args[1]),Path.of(args[2]),Path.of(args[3]));
            return;
        }
        var builder=TinyRemapper.newRemapper().withMappings(TinyUtils.createTinyMappingProvider(Path.of(args[1]),args[2],args[3]));
        if(args[0].equals("mod"))builder.extension(new MixinExtension());
        var mapper=builder.build();
        Path input=Path.of(args[4]),output=Path.of(args[5]);
        try(var out=new OutputConsumerPath.Builder(output).build()){
            if(args.length>6)mapper.readClassPath(Arrays.stream(args,6,args.length).map(Path::of).toArray(Path[]::new));
            out.addNonClassFiles(input,NonClassCopyMode.FIX_META_INF,mapper);
            mapper.readInputs(input);
            mapper.apply(out);
        }finally{mapper.finish();}
    }
}
