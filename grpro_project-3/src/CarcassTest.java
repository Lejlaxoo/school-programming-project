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
        world.setDay();

        carcass.act(world); // Første dagtur.
        assertSame(carcass, world.getTile(location));

        carcass.act(world); // Anden dagtur.
        assertSame(carcass, world.getTile(location));

        carcass.act(world); // Tredje dagtur.
        assertFalse(world.contains(carcass)); // Ådslet er fjernet.
        assertNull(world.getTile(location)); // Feltet er tomt.
    }
}
