import itumulator.simulator.Actor;
import itumulator.world.Location;
import itumulator.world.World;

/**
 * Repræsenterer en svamp i simulationen.
 *
 * Svampen udvikler sig i ådsler og bliver synlig på kortet,
 * når ådslet udløber. Svampen har en levetid, der afhænger
 * af mængden af kød i det ådsel, den er opstået fra.
 *
 * Svampen kan sprede sig til nærliggende ådsler, hvor der
 * endnu ikke findes en svamp. Hvis den spreder sig med succes,
 * reduceres dens egen levetid ikke den pågældende dag.
 */
public class Fungi implements Actor{

    /**
     * Bestemmer, hvor mange dage svampen kan leve,
     * efter den bliver synlig i simulationen.
     */
    private int lifetime; // Bestemmer hvor længe svampen kan leve, efter den bliver synlig.

    /**
     * Holder styr på, om det allerede er registreret som dag.
     * Bruges til at sikre, at svampens handlinger kun udføres
     * én gang ved overgangen til dag.
     */
    private boolean wasDay = false; // Holder styr på, om det allerede er dag. Bruges til at sikre, at svampens levetid kun ændres én gang pr. dag.

    /**
     * Opretter en ny svamp med en levetid baseret på
     * mængden af kød i det ådsel, den stammer fra.
     * Svampen får mindst én dags levetid.
     *
     * @param meat Mængden af kød i ådslet, som svampen
     *             opstår fra.
     */
    public Fungi(int meat) { 
        if (meat > 0) { // Et større ådsel giver svampen længere levetid
                lifetime = meat;
        } else {
                lifetime = 1; // Svampen får mindst 1 dags levetid.
        }
    } 

    /**
     * Undersøger, om svampen stadig har levetid tilbage.
     *
     * @return true hvis svampens levetid er større end nul,
     *         ellers false.
     */
    public boolean isAlive() { // Kontrollerer, om svampen stadig har levetid.
        return lifetime > 0;
    }

    /**
     * Udfører svampens handlinger i simulationen.
     *
     * Ved starten af en ny dag forsøger svampen at sprede sig
     * til nærliggende ådsler. Hvis den ikke spreder sig med
     * succes, reduceres dens levetid med én.
     * Når levetiden udløber, fjernes svampen fra verdenen.
     *
     * @param world Den verden, som svampen befinder sig i.
     */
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
    
    /**
     * Forsøger at sprede svampen til et nærliggende ådsel.
     *
     * Undersøger felterne inden for en afstand af to felter
     * fra svampens position. Hvis der findes et ådsel uden
     * en eksisterende svamp, oprettes en ny svamp i ådslet.
     * Den nye svamps levetid baseres på ådslets kødmængde.
     *
     * @param world Den verden, som svampen befinder sig i.
     * @return true hvis svampen fandt et ådsel og spredte sig
     *         til det, ellers false.
     */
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

