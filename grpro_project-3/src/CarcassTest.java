import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

import itumulator.world.Location;
import itumulator.world.World;

public class CarcassTest {
      @Test
    public void carcassDisappearsAfterThreeDayTurns() {

        World world = new World(2);
        Carcass carcass = new Carcass();
        Location location = new Location(0, 0);

        world.setTile(location, carcass);

        world.setDay(); // Første dagtur.
        carcass.act(world);
        assertSame(carcass, world.getTile(location));

        world.setNight(); // Nat mellem første og anden dag.
        carcass.act(world);

       
        world.setDay();  // Anden dagtur.
        carcass.act(world);
        assertSame(carcass, world.getTile(location));

        
        world.setNight(); // Nat mellem anden og tredje dag.
        carcass.act(world);

     
        world.setDay();    // Tredje dagtur.
        carcass.act(world);

        assertFalse(world.contains(carcass)); // Ådslet er fjernet.
        // Feltet er enten tomt eller indeholder en svamp.
        assertTrue(world.getTile(location) == null || world.getTile(location) instanceof Fungi);
    }
}

