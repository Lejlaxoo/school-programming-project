import java.util.Random;

import itumulator.simulator.Actor;
import itumulator.world.World;
import itumulator.world.Location;

public class Carcass implements Actor {
    private int meat; // hvr meget kød der er i ådslet
    private int fresh = 3; // ådslet ligger i tre dagture
    private boolean wasDay = false; // Holder styr på, om det allerede er dag
    private Fungi fungi = null; // Svampen, der lever inde i ådslet.

    public Carcass() {
        meat = 1; // kødemængden for at ådsel
    }

    public boolean hasFungi() {
        return fungi != null;
    } 

    public void setFungi(Fungi fungi) { // Gemmer en svamp inde i ådslet.
        if (this.fungi == null) {
            this.fungi = fungi;
        }
    }

    public Carcass(int amount ) { // hvor meget køde får en ådsel 
        if (amount <= 0) { // Kontrollerer, at ådslet får mindst 1 enhed kød.
            throw new IllegalArgumentException("Et ådsel skal have mindst 1 enhed kød.");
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
            
            growFungi(); 

            fresh --;
            if (isExpired()) {  // Hvis ådslets levetid er udløbet, fjernes det fra verdenen.
                Location location = world.getLocation(this);
                world.delete(this);
                
                if (fungi != null) {
                    world.setTile(location, fungi);
                }
                return;
            }
        }
            wasDay = world.isDay();
    }

    private void growFungi() {
    Random random = new Random();

    // Hvis ådslet ikke allerede har en svamp, er der 60 % chance for, at en svamp opstår.
    if (!hasFungi() && random.nextInt(100) < 60) {
        setFungi(new Fungi(meat));
    }
}
}
