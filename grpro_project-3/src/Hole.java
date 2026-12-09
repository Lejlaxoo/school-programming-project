import itumulator.simulator.Actor;
import itumulator.world.NonBlocking;
import itumulator.world.World;

/**
 * Repræsenterer et hul i simulationen.
 *
 * Hullet implementerer Actor og NonBlocking, hvilket betyder,
 * at det kan eksistere på et felt sammen med andre objekter
 * og indgå i simulationens handlinger.
 *
 * Dyrene kan bruge huller som skjulested, hvor de kan sove
 * og midlertidigt fjernes fra kortet.
 */
public class Hole implements Actor, NonBlocking {

    /**
     * Udfører hullets handlinger i simulationen.
     *
     * Hullet har ingen selvstændige handlinger, da det primært
     * fungerer som et skjulested for dyrene.
     *
     * @param world Den verden, som hullet befinder sig i.
     */
    @Override
    public void act(World world) {

    }
    
}