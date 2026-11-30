import itumulator.simulator.Actor;
import itumulator.world.World;

public class Carcass implements Actor {
    private int meat; // hvr meget kød der er i ådslet
    private int fresh = 3; // ådslet ligger i tre dagture
    private boolean wasDay = false; // Holder styr på, om det allerede er dag
    
    public Carcass() {
        meat = 1; // kødemængden for at ådsel
    }

    public Carcass(int amount ) { // hvor meget køde får en ådsel 
        if (amount <= 0) { // Kontrollerer, at ådslet får mindst 1 enhed kød.
            throw new IllegalArgumentException(
                "Et ådsel skal have mindst 1 enhed kød."
            );
        }
        meat = amount; 
    }

    public int getMeat() {
        return meat;
    }

    
    public boolean isExpired() { // Kontrollerer, om ådslets levetid er udløbet.
        return fresh <= 0; // Returnerer true, hvis ådslet ikke længere har levetid.
    }

    @Override 
    public void act(World world) {
        if (!world.contains(this)) { // Kontrollerer, om ådslet stadig findes i verdenen.
            return; // Hvis ikke, skal der ikke udføres flere handlinger.
        }

        if(world.isDay() && !wasDay) {  // Kontrollerer, om det er dag, og om det ikke allerede er registreret som dag.
            fresh --;
            if (isExpired()) {  // Hvis ådslets levetid er udløbet, fjernes det fra verdenen.
                world.delete(this);
                return;
            }
        }
            wasDay = world.isDay();
    }
}
