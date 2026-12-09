import java.util.Random;

import itumulator.simulator.Actor;
import itumulator.world.World;
import itumulator.world.Location;

/**
 * Repræsenterer et ådsel i simulationen.
 *
 * Et ådsel indeholder en bestemt mængde kød, som dyr kan spise.
 * Ådslet har en begrænset levetid på tre dagture og kan udvikle
 * svampe, mens det befinder sig i verdenen.
 *
 * Når ådslets levetid udløber, fjernes det fra verdenen.
 * Hvis der er vokset en svamp inde i ådslet, placeres svampen
 * på ådslets position.
 */
public class Carcass implements Actor {

    /**
     * Mængden af kød, som ådslet indeholder.
     */
    private int meat; // hvr meget kød der er i ådslet 

    /**
     * Antallet af dagture, ådslet har tilbage, før det udløber.
     */
    private int fresh = 3; // ådslet ligger i tre dagture

    /**
     * Holder styr på, om det allerede er registreret som dag.
     */
    private boolean wasDay = false; // Holder styr på, om det allerede er dag

    /**
     * Svampen, der eventuelt udvikler sig inde i ådslet.
     */
    private Fungi fungi = null; // Svampen, der lever inde i ådslet.

    /**
     * Opretter et nyt ådsel med én enhed kød.
     */
    public Carcass() {
        meat = 1; // kødemængden for at ådsel
    }

    /**
     * Undersøger, om der er en svamp inde i ådslet.
     *
     * @return true hvis ådslet indeholder en svamp,
     *         ellers false.
     */
    public boolean hasFungi() {
        return fungi != null;
    } 

    /**
     * Gemmer en svamp inde i ådslet.
     *
     * Hvis ådslet allerede indeholder en svamp, ændres det ikke.
     *
     * @param fungi Svampen, der skal gemmes i ådslet.
     */
    public void setFungi(Fungi fungi) { // Gemmer en svamp inde i ådslet.
        if (this.fungi == null) {
            this.fungi = fungi;
        }
    }

    /**
     * Opretter et nyt ådsel med en bestemt mængde kød.
     *
     * @param amount Mængden af kød, som ådslet skal have.
     * @throws IllegalArgumentException hvis kødmængden er
     *         mindre end eller lig med nul.
     */
    public Carcass(int amount ) { // hvor meget køde får en ådsel 
        if (amount <= 0) { // Kontrollerer, at ådslet får mindst 1 enhed kød.
            throw new IllegalArgumentException("Et ådsel skal have mindst 1 enhed kød.");
        }
        meat = amount; 
    }

    /**
     * Henter den aktuelle mængde kød i ådslet.
     *
     * @return Mængden af kød i ådslet.
     */
    public int getMeat() {
        return meat;
    }

    /**
     * Undersøger, om ådslets levetid er udløbet.
     *
     * @return true hvis ådslets resterende levetid er nul
     *         eller mindre, ellers false.
     */
    public boolean isExpired() { // Kontrollerer, om ådslets levetid er udløbet.
        return fresh <= 0; // Returnerer true, hvis ådslet ikke længere har levetid.
    }

    /**
     * Udfører ådslets handlinger i simulationen.
     *
     * Ved starten af en ny dag forsøger ådslet at udvikle
     * svampe, og dets resterende levetid reduceres med én.
     * Når levetiden udløber, fjernes ådslet fra verdenen.
     * Hvis ådslet indeholder en svamp, placeres svampen
     * på ådslets tidligere position.
     *
     * @param world Den verden, som ådslet befinder sig i.
     */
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

    /**
     * Forsøger at udvikle en svamp inde i ådslet.
     *
     * Hvis ådslet ikke allerede indeholder en svamp,
     * er der 60 procent sandsynlighed for, at en ny svamp
     * opstår. Svampens størrelse baseres på ådslets
     * aktuelle kødmængde.
     */
    private void growFungi() {
    Random random = new Random();

    // Hvis ådslet ikke allerede har en svamp, er der 60 % chance for, at en svamp opstår.
    if (!hasFungi() && random.nextInt(100) < 60) {
        setFungi(new Fungi(meat));
    }
}
}
