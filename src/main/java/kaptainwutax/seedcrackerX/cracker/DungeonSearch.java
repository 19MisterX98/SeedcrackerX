package kaptainwutax.seedcrackerX.cracker;

import kaptainwutax.seedcrackerX.cracker.decorator.Decorator;
import kaptainwutax.seedcrackerX.cracker.decorator.DeepDungeon;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.XoroshiroRandomSource;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.function.BooleanSupplier;
import java.util.stream.LongStream;

/**
 * Finds the upper 16 bits of the world seed with dungeons of 1.18 and above, which are placed by all 64 bits.
 */
public final class DungeonSearch {
    /** With more structure seeds than this the search takes too long. */
    public static final int MAX_STRUCTURE_SEEDS = 40_000;
    /** The search only starts when fewer wrong world seeds than this are expected to match by chance. */
    private static final double MAX_WRONG = 0.01D;
    /** The same when some dungeons are left out. */
    private static final double MAX_WRONG_WITH_MISSES = 0.0001D;

    private final long[] structureSeeds;
    private final List<Decorator.Data<?>> dungeons;
    private final BooleanSupplier shouldTerminate;

    public DungeonSearch(Set<Long> structureSeeds, List<Decorator.Data<?>> dungeons, BooleanSupplier shouldTerminate) {
        this.structureSeeds = structureSeeds.stream().mapToLong(Long::longValue).toArray();
        this.dungeons = new ArrayList<>(dungeons);
        //Deep dungeons have fewer attempts, so they rule out a seed faster.
        this.dungeons.sort(Comparator.comparing(d -> !(d.feature instanceof DeepDungeon)));
        this.shouldTerminate = shouldTerminate;
    }

    public boolean hasEnoughData() {
        return this.structureSeeds.length <= MAX_STRUCTURE_SEEDS && this.dungeons.size() >= 3 && expectedWrong(0) < MAX_WRONG;
    }

    /**
     * World seeds that match all dungeons. If there are none, a few dungeons are allowed to be wrong (a moved spawner for
     * example), as long as the others still rule out a match by chance.
     */
    public List<Long> search() {
        List<Long> result = search(0);
        for (int misses = 1; result.isEmpty() && misses <= this.dungeons.size() / 4; misses++) {
            if (this.shouldTerminate.getAsBoolean() || expectedWrong(misses) > MAX_WRONG_WITH_MISSES) break;
            result = search(misses);
        }
        return result;
    }

    private List<Long> search(int misses) {
        return LongStream.of(this.structureSeeds).parallel().boxed().flatMap(structureSeed -> {
            WorldgenRandom rand = new WorldgenRandom(new XoroshiroRandomSource(0));
            List<Long> matches = new ArrayList<>();
            for (long upperBits = 0; upperBits < 1 << 16; upperBits++) {
                if ((upperBits & 0xFFF) == 0 && this.shouldTerminate.getAsBoolean()) break;
                long worldSeed = (upperBits << 48) | structureSeed;
                if (matches(worldSeed, misses, rand)) matches.add(worldSeed);
            }
            return matches.stream();
        }).toList();
    }

    private boolean matches(long worldSeed, int misses, WorldgenRandom rand) {
        for (Decorator.Data<?> dungeon : this.dungeons) {
            if (!dungeon.testStart(worldSeed, rand) && --misses < 0) return false;
        }
        return true;
    }

    /** How many wrong world seeds match all but the given number of dungeons by chance. */
    private double expectedWrong(int misses) {
        double[] chances = this.dungeons.stream().mapToDouble(DungeonSearch::chance).sorted().toArray();
        double expected = this.structureSeeds.length * 65536.0D;
        for (int i = 0; i < misses; i++) {
            expected *= (double) (chances.length - i) / (i + 1);
        }
        //The dungeons left out could be the ones that say the most.
        for (int i = misses; i < chances.length; i++) {
            expected *= chances[i];
        }
        return expected;
    }

    /** Attempts per chunk / possible positions. */
    private static double chance(Decorator.Data<?> dungeon) {
        return dungeon.feature instanceof DeepDungeon ? 4.0D / (16 * 16 * 58) : 10.0D / (16 * 16 * 320);
    }
}
