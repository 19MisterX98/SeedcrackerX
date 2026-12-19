package kaptainwutax.seedcrackerX.cracker;

import com.seedfinding.mcbiome.biome.Biome;
import com.seedfinding.mcbiome.source.BiomeSource;
import com.seedfinding.mccore.version.MCVersion;
import kaptainwutax.seedcrackerX.config.Config;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.BiomeResolver;
import java.util.Objects;

public class BiomeData {

    public final Biome biome;
    public final int x;
    public final int z;
    private final ResourceKey<net.minecraft.world.level.biome.Biome> modernBiome;

    public BiomeData(Biome biome, int x, int z) {
        this.biome = biome;
        this.x = x;
        this.z = z;
        this.modernBiome = null;
    }

    public BiomeData(ResourceKey<net.minecraft.world.level.biome.Biome> biome, int x, int z) {
        this.biome = null;
        this.x = x;
        this.z = z;
        this.modernBiome = biome;
    }

    public boolean isModern() {
        return modernBiome != null;
    }

    public boolean test(BiomeResolver resolver) {
        return resolver.getBiome(x, 0, z).is(modernBiome);
    }

    public boolean test(BiomeSource source) {
        if (Config.get().getVersion().isNewerOrEqualTo(MCVersion.v1_15)) {
            return source.getBiomeForNoiseGen(this.x, 0, this.z) == this.biome;
        } else {
            return source.getBiome(this.x, 0, this.z) == this.biome;
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof BiomeData)) return false;
        BiomeData data = (BiomeData) o;
        if (isModern() || data.isModern()) {
            return Objects.equals(modernBiome, data.modernBiome);
        }
        return this.biome == data.biome;
    }

    @Override
    public int hashCode() {
        return isModern() ? modernBiome.hashCode() : this.biome.getName().hashCode();
    }
}
