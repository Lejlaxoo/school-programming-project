import itumulator.simulator.Actor;
import itumulator.world.Location;
import itumulator.world.NonBlocking;
import itumulator.world.World;

public class Fungi implements Actor, NonBlocking{
    private int lifetime; // Bestemmer hvor længe svampen kan leve, efter den bliver synlig.
     private boolean wasDay = false; // Holder styr på, om det allerede er dag. Bruges til at sikre, at svampens levetid kun ændres én gang pr. dag.

        public Fungi(int meat) { 
            if (meat > 0) { // Et større ådsel giver svampen længere levetid
                lifetime = meat;
            } else {
                lifetime = 1; // Svampen får mindst 1 dags levetid.
            }
        } 
        public boolean isAlive() { // Kontrollerer, om svampen stadig har levetid.
        return lifetime > 0;
    }

    @Override 
     public void act(World world) { 
         if (!world.contains(this)) {
            return;
        }

        if (world.isDay() && !wasDay) { 
            boolean spread = spreadToNearbyCarcass(world); //Svampen forsøger at sprede sig til andre ådsler.

        if (!spread) {
            lifetime--;
            } 

        if (!isAlive()) {
             world.delete(this);
            return;
            } 
        }  
       wasDay = world.isDay(); 
    } 
     
    private boolean spreadToNearbyCarcass(World world) { // Finder ådsler i nærheden, som svampen kan sprede sig til.
          if (!world.isOnTile(this)) {
            return false;
        }
      
        Location location = world.getLocation(this);   // Finder svampens placering på kortet.

        
        
        for (Location surroundingTile : world.getSurroundingTiles(location, 2)) { // Finder felter inden for en afstand på 2 felter. Det giver svampen mulighed for at sprede sporer lidt længere.
            Object object = world.getTile(surroundingTile); // Henter objektet på det valgte felt.

            if (object instanceof Carcass carcass) { // Kontrollerer, om feltet indeholder et ådsel.
                if (!carcass.hasFungi()) {
                    carcass.setFungi(new Fungi(carcass.getMeat()));  // Opretter en ny svamp i det fundne ådsel. Den nye svamps levetid afhænger af ådslets kødmængde.

                    return true; // Svampen har fundet et nyt ådsel at sprede sig til.
                }
            }
        }
        return false; // Returnerer false, hvis der ikke blev fundet et ådsel, som svampen kunne sprede sig til.
    }
}

