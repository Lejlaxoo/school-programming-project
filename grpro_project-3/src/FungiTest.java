import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
   
import itumulator.world.Location;
import itumulator.world.World;
  
    public class FungiTest {
    
        @Test
        public void fungiCanLiveInsideCarcass() {
    
            World world = new World(2);
            Carcass carcass = new Carcass(2);  // Opretter et ådsel og en svamp.
            Fungi fungi = new Fungi(carcass.getMeat());
    
            Location location = new Location(0, 0);
            world.setTile(location, carcass); // Placerer ådslet på kortet.

            carcass.setFungi(fungi);   // Lægger svampen ind i ådslet.
            assertTrue(carcass.hasFungi()); // Kontrollerer, at ådslet indeholder en svamp.
            assertFalse(world.contains(fungi));  // Kontrollerer, at svampen endnu ikke er synlig på kortet.
        }
    
        @Test
        public void fungiSpreadsToNearbyCarcass() {
    
            World world = new World(2);
            Carcass firstCarcass = new Carcass(2); // Opretter den første svamp og dens ådsel.
            Fungi fungi = new Fungi(2);
    
            Carcass secondCarcass = new Carcass(2);  // Opretter et andet ådsel, som svampen kan sprede sig til.
            Location fungiLocation = new Location(0, 0);
            Location carcassLocation = new Location(1, 0);
    
            
            world.setTile(fungiLocation, fungi);
            world.setTile(carcassLocation, secondCarcass);
            world.setDay();
            fungi.act(world);
    
            assertTrue(secondCarcass.hasFungi()); // Kontrollerer, at svampen har spredt sig til det nye ådsel.
        } 
    
        @Test
        public void fungiDiesWhenItCannotSpread() {
    
            World world = new World(2);
            Fungi fungi = new Fungi(1);  // Opretter en svamp med 1 dags levetid.
    
            Location location = new Location(0, 0);
            world.setTile(location, fungi);  // Placerer svampen på kortet uden andre ådsler i nærheden.
    
            
            world.setDay(); // Svampen forsøger at sprede sig, men finder ingen ådsler.
            fungi.act(world);
    
            assertFalse(world.contains(fungi));    // Kontrollerer, at svampen er fjernet fra verdenen.
        }
    
        @Test
        public void fungiBecomesVisibleWhenCarcassDisappears() {
    
            World world = new World(2);
            Carcass carcass = new Carcass(2); // Opretter et ådsel med en svamp indeni.
            Fungi fungi = new Fungi(2);
    
            Location location = new Location(0, 0);
    
            world.setTile(location, carcass);
            carcass.setFungi(fungi);
    
            world.setDay();   // Første dagtur.
            carcass.act(world);
    
            world.setNight(); // Første nat.
            carcass.act(world);
    
            world.setDay(); // Anden dagtur.
            carcass.act(world);
    
            world.setNight(); // Anden nat.
            carcass.act(world);
    
            world.setDay(); // Tredje dagtur, hvor ådslet forsvinder.
            carcass.act(world);
    
            assertFalse(world.contains(carcass));  // Kontrollerer, at ådslet er fjernet.
    
            assertSame(fungi, world.getTile(location));  // Kontrollerer, at svampen nu er placeret på kortet.
        }

        @Test
        public void fungiSpreadsTwoTilesAway() {
            World world = new World(5);
            Fungi fungi = new Fungi(2);
            Carcass carcass = new Carcass(2);

            Location fungiLocation = new Location(0, 0);
            Location carcassLocation = new Location(2, 0);

            world.setTile(fungiLocation, fungi);
            world.setTile(carcassLocation, carcass);

            assertFalse(carcass.hasFungi()); // Ådslet har endnu ingen svamp.

            world.setDay();
            fungi.act(world);

            assertTrue(carcass.hasFungi()); // Svampen har spredt sig.
        }

        @Test
            public void largerCarcassGivesFungiLongerLifetime() {
            World world = new World(2);

            Carcass smallCarcass = new Carcass(1);
            Carcass bigCarcass = new Carcass(2);

            Fungi smallFungi = new Fungi(smallCarcass.getMeat());
            Fungi bigFungi = new Fungi(bigCarcass.getMeat());

            world.setTile(new Location(0, 0), smallFungi);
            world.setTile(new Location(1, 0), bigFungi);

            world.setDay();

            smallFungi.act(world);
            bigFungi.act(world);

            assertFalse(world.contains(smallFungi)); // Den lille svamp dør.
            assertTrue(world.contains(bigFungi)); // Den store svamp lever.

            world.setNight();
            bigFungi.act(world);

            world.setDay();
            bigFungi.act(world);

            assertFalse(world.contains(bigFungi)); // Den store svamp dør.
        }
    }


