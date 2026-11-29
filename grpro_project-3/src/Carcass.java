import itumulator.simulator.Actor;
import itumulator.world.World;

public class Carcass implements Actor {
    private int meat; // hvr meget kød der er i ådslet
    private int fresh = 3; // ådslet ligger i tre dagture
    
    public Carcass() {
        meat = 1; // kødemængden for at ådsel
    }

    public Carcass(int amount ) { // hvor meget køde får en ådsel 
        meat = amount; 
    }

    public int getMeat() {
        return meat;
    }

    @Override 
    public void act(World world) {
        if(world.isDay()) {
            fresh --;

            if(fresh == 0)  {
                world.delete(this); // fjerner ådslet efter tredje dagtur
            }
        }
    }
}
